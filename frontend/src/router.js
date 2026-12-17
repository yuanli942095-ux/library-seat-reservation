import { createRouter, createWebHistory } from 'vue-router'
import Login from './views/Login.vue'
import Shell from './views/Shell.vue'
import Home from './views/Home.vue'
import Seats from './views/Seats.vue'
import Reservations from './views/Reservations.vue'
import Notices from './views/Notices.vue'
import Staff from './views/Staff.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login },
    {
      path: '/',
      component: Shell,
      children: [
        { path: '', component: Home },
        { path: 'seats', component: Seats },
        { path: 'reservations', component: Reservations },
        { path: 'notices', component: Notices },
        { path: 'staff', component: Staff }
      ]
    }
  ]
})

router.beforeEach((to) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) {
    return '/login'
  }
})

export default router
