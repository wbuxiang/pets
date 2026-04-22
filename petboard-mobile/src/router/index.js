import {createRouter, createWebHistory} from 'vue-router';

const routes = [
    {path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: {title: '登录', public: true}},
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/Register.vue'),
        meta: {title: '注册', public: true}
    },
    {path: '/', name: 'Home', component: () => import('@/views/Home.vue'), meta: {title: '首页'}},
    {path: '/board', name: 'Board', component: () => import('@/views/Board.vue'), meta: {title: '寄养看板'}},
    {path: '/order', name: 'Order', component: () => import('@/views/Order.vue'), meta: {title: '我的订单'}},
    {path: '/my', name: 'My', component: () => import('@/views/My.vue'), meta: {title: '个人中心'}},
    {path: '/timeline', name: 'Timeline', component: () => import('@/views/Timeline.vue'), meta: {title: '寄养动态'}},
    {path: '/booking', name: 'Booking', component: () => import('@/views/Booking.vue'), meta: {title: '智能预约'}}
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

router.beforeEach((to, from, next) => {
    document.title = to.meta?.title ? `PetBoard - ${to.meta.title}` : 'PetBoard';
    const token = localStorage.getItem('token');
    if (!to.meta?.public && !token) {
        next('/login');
        return;
    }
    next();
});

export default router;
