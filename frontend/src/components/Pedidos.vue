<script setup>
import { ref, onMounted } from 'vue'
import { api } from '../api'

const pedidos = ref([])
const clientes = ref([])
const productos = ref([])
const vacio = () => ({ id: null, clienteId: '', productoId: '', cantidad: 1 })
const form = ref(vacio())
const error = ref('')

async function ejecutar(accion) {
  error.value = ''
  try {
    await accion()
    pedidos.value = await api('pedidos')
  } catch (e) {
    error.value = e.message
  }
}

const guardar = () => ejecutar(async () => {
  const { id } = form.value
  await api(id ? `pedidos/${id}` : 'pedidos', id ? 'PUT' : 'POST', form.value)
  form.value = vacio()
})
const editar = (p) => {
  form.value = { id: p.id, clienteId: p.cliente.id, productoId: p.producto.id, cantidad: p.cantidad }
}
const eliminar = (id) => ejecutar(() => api(`pedidos/${id}`, 'DELETE'))

onMounted(() => ejecutar(async () => {
  clientes.value = await api('clientes')
  productos.value = await api('productos')
}))
</script>

<template>
  <form @submit.prevent="guardar">
    <select v-model="form.clienteId" required>
      <option value="" disabled>Cliente</option>
      <option v-for="c in clientes" :key="c.id" :value="c.id">{{ c.nombre }}</option>
    </select>
    <select v-model="form.productoId" required>
      <option value="" disabled>Producto</option>
      <option v-for="p in productos" :key="p.id" :value="p.id">{{ p.nombre }} (${{ p.precio }})</option>
    </select>
    <input v-model.number="form.cantidad" type="number" min="1" required />
    <button>{{ form.id ? 'Actualizar' : 'Agregar' }}</button>
    <button v-if="form.id" type="button" @click="form = vacio()">Cancelar</button>
  </form>
  <p v-if="error" class="error">{{ error }}</p>
  <table>
    <thead>
      <tr><th>id</th><th>cliente</th><th>producto</th><th>cantidad</th><th>total</th><th></th></tr>
    </thead>
    <tbody>
      <tr v-for="p in pedidos" :key="p.id">
        <td>{{ p.id }}</td>
        <td>{{ p.cliente.nombre }}</td>
        <td>{{ p.producto.nombre }}</td>
        <td>{{ p.cantidad }}</td>
        <td>${{ p.total.toFixed(2) }}</td>
        <td>
          <button @click="editar(p)">Editar</button>
          <button @click="eliminar(p.id)">Eliminar</button>
        </td>
      </tr>
    </tbody>
  </table>
</template>
