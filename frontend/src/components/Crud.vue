<script setup>
import { ref, onMounted } from 'vue'
import { api } from '../api'

const props = defineProps({ recurso: String, campos: Array })
const filas = ref([])
const form = ref({})
const error = ref('')

async function ejecutar(accion) {
  error.value = ''
  try {
    await accion()
    filas.value = await api(props.recurso)
  } catch (e) {
    error.value = e.message
  }
}

const guardar = () => ejecutar(async () => {
  const { id } = form.value
  await api(id ? `${props.recurso}/${id}` : props.recurso, id ? 'PUT' : 'POST', form.value)
  form.value = {}
})
const eliminar = (id) => ejecutar(() => api(`${props.recurso}/${id}`, 'DELETE'))

onMounted(() => ejecutar(async () => {}))
</script>

<template>
  <form @submit.prevent="guardar">
    <input v-for="c in campos" :key="c.id" v-model="form[c.id]" :type="c.tipo"
           :placeholder="c.id" step="0.01" required />
    <button>{{ form.id ? 'Actualizar' : 'Agregar' }}</button>
    <button v-if="form.id" type="button" @click="form = {}">Cancelar</button>
  </form>
  <p v-if="error" class="error">{{ error }}</p>
  <table>
    <thead>
      <tr><th>id</th><th v-for="c in campos" :key="c.id">{{ c.id }}</th><th></th></tr>
    </thead>
    <tbody>
      <tr v-for="f in filas" :key="f.id">
        <td>{{ f.id }}</td>
        <td v-for="c in campos" :key="c.id">{{ f[c.id] }}</td>
        <td>
          <button @click="form = { ...f }">Editar</button>
          <button @click="eliminar(f.id)">Eliminar</button>
        </td>
      </tr>
    </tbody>
  </table>
</template>
