package com.example.pizzeriaapp.datos

import org.junit.Assert.*
import org.junit.Test

class PizzeriaRepositorioTest {
    @Test fun crudClientes() {
        val repo = PizzeriaRepositorio(false)
        val c = repo.registrarCliente("Pedro Soto","987654321","Iquique","Sin ají")
        assertEquals(1,repo.clientes.value.size)
        repo.editarCliente(c.id,"Pedro Soto","987654321","Alto Hospicio","Sin queso")
        assertEquals("Alto Hospicio",repo.clientes.value.single().direccion)
        repo.eliminarCliente(c.id)
        assertTrue(repo.clientes.value.isEmpty())
    }
    @Test fun validacionCliente() {
        val r=PizzeriaRepositorio(false)
        assertThrows(IllegalArgumentException::class.java){r.registrarCliente("P","123")}
        r.registrarCliente("Pedro","987654321")
        assertThrows(IllegalArgumentException::class.java){r.registrarCliente("Juan","987654321")}
        assertEquals(1,r.clientes.value.size)
    }
    @Test fun cicloPedidoAsignacionYNuevosEstados() {
        val r=PizzeriaRepositorio(false)
        val c=r.registrarCliente("María González","999999999","Iquique")
        val p=r.registrarPedidoDetalle(c.id,"Pepperoni",2,"Mediana","Av. Principal 123","")
        assertEquals("Pendiente",p.estado)
        assertEquals("En preparación",r.avanzarPedido(p.id).estado)
        assertThrows(IllegalArgumentException::class.java){r.avanzarPedido(p.id)}
        r.asignarRepartidor(p.id,"Pedro")
        assertEquals("En camino",r.avanzarPedido(p.id).estado)
        assertEquals("Entregado",r.avanzarPedido(p.id).estado)
        assertThrows(IllegalArgumentException::class.java){r.cancelarPedido(p.id)}
        assertTrue(r.eventos.value.size >= 5)
    }
    @Test fun editarEliminarYConsultaPrivada() {
        val r=PizzeriaRepositorio(false)
        val c=r.registrarCliente("María González","999999999","Iquique")
        val p=r.registrarPedidoDetalle(c.id,"Margarita",1,"Pequeña","Retiro en local","")
        assertThrows(IllegalArgumentException::class.java){r.consultarPorCodigo("999999999","CODIGO-FALSO")}
        assertEquals(p.id,r.consultarPorCodigo("999999999",p.codigoSeguimiento).single().id)
        val editado=r.editarPedido(p.id,3,"Familiar","Av. Principal 123","sin aceitunas")
        assertEquals(3,editado.cantidad)
        r.eliminarPedido(p.id)
        assertTrue(r.pedidos.value.isEmpty())
    }
    @Test fun descuentoIvaYRestore() {
        val r=PizzeriaRepositorio(false)
        r.registrarCliente("María González","999999999")
        val p=r.registrarPedido(4)
        assertEquals(51408.0,p.calcularTotal(),0.01)
        val copia=PizzeriaRepositorio(false)
        copia.restaurar(r.exportar())
        assertEquals(r.resumen.value.totalPedidos,copia.resumen.value.totalPedidos)
        assertEquals(p.codigoSeguimiento,copia.pedidos.value.single().codigoSeguimiento)
    }
    @Test fun estadosInvalidosNoAlteranDatos() {
        val r=PizzeriaRepositorio(false)
        r.registrarCliente("Ana Flores","987654321")
        r.registrarPedido(1)
        assertEquals("Cancelado",r.cancelarPedido(1).estado)
        assertThrows(IllegalArgumentException::class.java){r.avanzarPedido(1)}
        assertEquals(1,r.resumen.value.totalPedidos)
    }
}
