package com.example.pizzeriaapp.di

import android.content.Context
import com.example.pizzeriaapp.modelo.*
import org.json.JSONArray
import org.json.JSONObject

/** Guarda únicamente datos operativos locales; las credenciales están en otra preferencia. */
class PersistenciaLocal(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("datos_pizzeria", Context.MODE_PRIVATE)

    fun cargar(): EstadoPizzeria? {
        val texto = prefs.getString("estado", null) ?: return null
        val raiz = JSONObject(texto)
        val clientes = raiz.getJSONArray("clientes").let { arr -> (0 until arr.length()).map { i ->
            val j = arr.getJSONObject(i)
            Cliente(j.getString("nombre"), j.getString("telefono"), j.optString("direccion"),
                j.optString("preferencias"), j.getInt("id"))
        } }
        val pedidos = raiz.getJSONArray("pedidos").let { arr -> (0 until arr.length()).map { i ->
            val j = arr.getJSONObject(i)
            val ingredientes = j.getJSONObject("ingredientes").let { objeto ->
                objeto.keys().asSequence().associateWith { key -> objeto.getInt(key) }
            }
            Pedido(j.getInt("id"), Producto(j.getString("producto"), j.getDouble("precio"), ingredientes),
                j.getInt("cantidad"), j.optString("clienteNombre"), j.optString("estado", "Pendiente"),
                j.optInt("clienteId"), j.optString("clienteTelefono"), j.optString("tamano", "Mediana"),
                j.optString("entrega", "Retiro en local"), j.optString("extras"), j.optString("repartidor"),
                j.optString("codigo"), j.optLong("fecha", System.currentTimeMillis()))
        } }
        val eventos = raiz.getJSONArray("eventos").let { arr -> (0 until arr.length()).map { i ->
            val j = arr.getJSONObject(i)
            EventoPizzeria(j.getInt("id"), j.getString("categoria"), j.getString("descripcion"),
                if (j.isNull("pedidoId")) null else j.getInt("pedidoId"), j.getLong("instante"))
        } }
        return EstadoPizzeria(clientes, pedidos, eventos)
    }

    fun guardar(estado: EstadoPizzeria) {
        val raiz = JSONObject()
        raiz.put("clientes", JSONArray().apply {
            estado.clientes.forEach { c -> put(JSONObject().apply {
                put("id", c.id); put("nombre", c.nombre); put("telefono", c.telefono)
                put("direccion", c.direccion); put("preferencias", c.preferencias)
            }) }
        })
        raiz.put("pedidos", JSONArray().apply {
            estado.pedidos.forEach { p -> put(JSONObject().apply {
                put("id", p.id); put("producto", p.producto.nombre); put("precio", p.producto.precio)
                put("ingredientes", JSONObject().apply { p.producto.ingredientes.forEach { (k,v) -> put(k, v) } })
                put("cantidad", p.cantidad); put("clienteNombre", p.clienteNombre)
                put("clienteId", p.clienteId); put("clienteTelefono", p.clienteTelefono)
                put("estado", p.estado); put("tamano", p.tamano); put("entrega", p.instruccionesEntrega)
                put("extras", p.extras); put("repartidor", p.repartidor)
                put("codigo", p.codigoSeguimiento); put("fecha", p.creadoEn)
            }) }
        })
        raiz.put("eventos", JSONArray().apply {
            estado.eventos.forEach { e -> put(JSONObject().apply {
                put("id", e.id); put("categoria", e.categoria); put("descripcion", e.descripcion)
                put("pedidoId", e.pedidoId ?: JSONObject.NULL); put("instante", e.instante)
            }) }
        })
        prefs.edit().putString("estado", raiz.toString()).apply()
    }
}
