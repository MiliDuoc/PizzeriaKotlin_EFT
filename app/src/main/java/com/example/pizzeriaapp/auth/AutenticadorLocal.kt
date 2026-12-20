package com.example.pizzeriaapp.auth

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Autenticación local educativa. Sin contraseñas predeterminadas ni credenciales en el código. */
class AutenticadorLocal(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("cuenta_personal", Context.MODE_PRIVATE)
    private val random = SecureRandom()
    private val _autenticado = MutableStateFlow(false)
    val autenticado: StateFlow<Boolean> = _autenticado
    val cuentaCreada: Boolean get() = prefs.contains("usuario")
    val usuario: String get() = prefs.getString("usuario", "") ?: ""

    private fun salt(): ByteArray = ByteArray(16).also { random.nextBytes(it) }
    private fun b64(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun from64(text: String) = Base64.decode(text, Base64.NO_WRAP)
    private fun hash(texto: String, sal: ByteArray): ByteArray {
        val spec = PBEKeySpec(texto.toCharArray(), sal, 160_000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
    private fun comparar(texto: String, prefijo: String): Boolean {
        val sal = prefs.getString("${prefijo}_salt", null) ?: return false
        val resumen = prefs.getString("${prefijo}_hash", null) ?: return false
        return MessageDigest.isEqual(hash(texto, from64(sal)), from64(resumen))
    }
    private fun claveValida(clave: String) = clave.length >= 8 && clave.any(Char::isDigit) && clave.any(Char::isLetter)
    private fun nuevoCodigo(): String = ByteArray(12).also { random.nextBytes(it) }
        .joinToString("") { "%02X".format(it.toInt() and 0xff) }

    /** El código de recuperación solo se devuelve una vez; no se guarda en texto plano. */
    @Synchronized fun crearCuenta(usuario: String, clave: String): String {
        require(!cuentaCreada) { "La cuenta ya fue creada." }
        require(usuario.trim().length >= 4) { "El usuario necesita al menos 4 caracteres." }
        require(claveValida(clave)) { "Usa una clave de 8 caracteres con letras y números." }
        val codigo = nuevoCodigo()
        val s1 = salt(); val s2 = salt()
        check(prefs.edit().putString("usuario", usuario.trim())
            .putString("password_salt", b64(s1)).putString("password_hash", b64(hash(clave, s1)))
            .putString("recovery_salt", b64(s2)).putString("recovery_hash", b64(hash(codigo, s2)))
            .commit()) { "No se pudieron guardar las credenciales." }
        // La cuenta queda creada, pero el usuario debe guardar el código y luego ingresar.
        _autenticado.value = false
        return codigo
    }

    @Synchronized fun ingresar(usuario: String, clave: String) {
        val bloqueo = prefs.getLong("bloqueo_hasta", 0L)
        require(System.currentTimeMillis() >= bloqueo) { "Demasiados intentos. Espera 30 segundos." }
        val valido = usuario.trim() == this.usuario && comparar(clave, "password")
        if (!valido) {
            val fallos = prefs.getInt("intentos", 0) + 1
            prefs.edit().putInt("intentos", if (fallos >= 5) 0 else fallos)
                .putLong("bloqueo_hasta", if (fallos >= 5) System.currentTimeMillis()+30_000 else 0L).apply()
            throw IllegalArgumentException("Usuario o contraseña incorrectos.")
        }
        prefs.edit().putInt("intentos", 0).putLong("bloqueo_hasta", 0L).apply()
        _autenticado.value = true
    }

    @Synchronized fun recuperar(usuario: String, codigo: String, nuevaClave: String): String {
        require(usuario.trim() == this.usuario && comparar(codigo.trim().uppercase(), "recovery")) {
            "Usuario o código de recuperación incorrectos."
        }
        require(claveValida(nuevaClave)) { "Usa una contraseña de 8 caracteres con letras y números." }
        val nuevo = nuevoCodigo()
        val s1 = salt(); val s2 = salt()
        check(prefs.edit().putString("password_salt", b64(s1))
            .putString("password_hash", b64(hash(nuevaClave, s1)))
            .putString("recovery_salt", b64(s2)).putString("recovery_hash", b64(hash(nuevo, s2)))
            .putInt("intentos", 0).putLong("bloqueo_hasta", 0L).commit()) { "No se pudo actualizar la contraseña." }
        _autenticado.value = false
        return nuevo
    }

    fun salir() { _autenticado.value = false }
}
