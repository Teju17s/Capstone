import Vue from 'vue'
import Router from 'vue-router'
import BookFD from '../components/BookFD.vue'
import FDList from '../components/FDList.vue'

Vue.use(Router)

export default new Router({
  mode: 'history',
  routes: [
    { path: '/', name: 'BookFD', component: BookFD },
    { path: '/fd-list', name: 'FDList', component: FDList }
  ]
})
