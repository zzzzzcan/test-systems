import {createRouter, createWebHistory} from 'vue-router'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            name: 'Manager',
            component: () => import('@/views/Manager.vue'),
            redirect: '/home',
            children: [
                {path: 'home', name: 'Home', component: () => import('@/views/manager/Home.vue')},
                {path: 'book', name: 'Book', component: () => import('@/views/manager/Book.vue')},
                {path: 'category', name: 'Category', component: () => import('@/views/manager/Category.vue')},
                {path: 'user', name: 'User', component: () => import('@/views/manager/User.vue')},
                {path: 'borrow', name: 'Borrow', component: () => import('@/views/manager/Borrow.vue')},
                {path: 'notice', name: 'Notice', component: () => import('@/views/manager/Notice.vue')},
                {path: 'readerBook', name: 'ReaderBook', component: () => import('@/views/reader/Book.vue')},
                {path: 'myBorrow', name: 'MyBorrow', component: () => import('@/views/reader/MyBorrow.vue')},
            ]
        },
        {
            path: '/login',
            name: 'Login',
            component: () => import('@/views/Login.vue'),
        },
        {
            path: '/register',
            name: 'Register',
            component: () => import('@/views/Register.vue'),
        }

    ]
})

router.beforeEach(to => {
    if (to.name === 'Login'||to.name === 'Register') {
        return true;
    }
    const token = localStorage.getItem('login-user');
    if (token) {
        return true
    } else {
        return { path: '/login' }
    }
})

export default router