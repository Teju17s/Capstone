<!-- <template>
  <div id="app">
    <h2 style="text-align:center">FD Module Sample</h2>
    <div style="display:flex;gap:20px;justify-content:center;padding:20px">
      <book-fd></book-fd>
      <fd-list></fd-list>
    </div>
  </div>
</template>
<script>
import BookFd from './components/BookFD.vue'
import FDList from './components/FDList.vue'

export default {components:{BookFd,FDList}}
</script> -->





<template>
  <div id="app">
    
    <router-view></router-view> <!-- This is where the current page/component will render -->
  </div>
</template>

<script>
export default {}
</script>
