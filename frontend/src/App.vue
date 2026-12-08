<script setup>
import { ref } from 'vue'
import Crud from './components/Crud.vue'
import Pedidos from './components/Pedidos.vue'

const vista = ref('clientes')
</script>

<template>
  <main>
    <h1>Tienda</h1>
    <nav>
      <button v-for="v in ['clientes', 'productos', 'pedidos']" :key="v"
              :class="{ activo: vista === v }" @click="vista = v">{{ v }}</button>
    </nav>
    <Crud v-if="vista === 'clientes'" key="c" recurso="clientes"
          :campos="[{ id: 'nombre', tipo: 'text' }, { id: 'email', tipo: 'email' }]" />
    <Crud v-else-if="vista === 'productos'" key="p" recurso="productos"
          :campos="[{ id: 'nombre', tipo: 'text' }, { id: 'precio', tipo: 'number' }]" />
    <Pedidos v-else />
  </main>
</template>
