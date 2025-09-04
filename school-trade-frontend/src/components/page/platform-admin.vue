<template>
    <div style="background-color: #f5f7fa; min-height: 100vh; display: flex; flex-direction: column;">
        <el-container style="flex: 1;">
            <!-- 顶部导航栏 -->
            <el-header style="height: 64px; padding: 0; box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);">
                <div class="header">
                    <div class="app-name">
                        <router-link to="/platform-admin">
                            <span style="color: #fff; font-weight: 600;">后台管理系统</span>
                        </router-link>
                    </div>
                    <div class="app-title">
                        <span style="color: #fff;">欢迎您，{{admin.nickname}}</span>
                    </div>
                    <div class="app-logOut">
                        <el-button type="primary" icon="el-icon-switch-button" @click="logout" size="small">退出登录</el-button>
                    </div>
                </div>
            </el-header>
            
            <el-container style="height: calc(100vh - 64px);">
                <!-- 侧边栏 -->
                <el-aside width="220px" style="background-color: #001529; box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);">
                    <el-menu
                        default-active="4"
                        class="el-menu-vertical-demo"
                        @select="handleSelect"
                        background-color="#001529"
                        text-color="#bfbfbf"
                        active-text-color="#1890ff"
                        style="border-right: none;">
                        <el-menu-item index="4" style="margin: 8px 0;">
                            <i class="el-icon-odometer" style="color: #1890ff;"></i>
                            <span slot="title">仪表盘</span>
                        </el-menu-item>
                        <el-menu-item index="1" style="margin: 8px 0;">
                            <i class="el-icon-goods" style="color: #52c41a;"></i>
                            <span>商品管理</span>
                        </el-menu-item>
                        <el-menu-item index="2" style="margin: 8px 0;">
                            <i class="el-icon-s-goods" style="color: #faad14;"></i>
                            <span slot="title">订单管理</span>
                        </el-menu-item>
                        <el-menu-item index="3" style="margin: 8px 0;">
                            <i class="el-icon-s-custom" style="color: #f56c6c;"></i>
                            <span slot="title">用户管理</span>
                        </el-menu-item>
                    </el-menu>
                </el-aside>
                
                <!-- 主内容区 -->
                <el-main style="padding: 20px; background-color: #f0f2f5; overflow: auto;">
                    <div class="content-wrapper">
                        <transition name="fade-transform" mode="out-in">
                            <IdleGoods v-if="mode == 1" key="1"></IdleGoods>
                            <orderList v-if="mode == 2" key="2"></orderList>
                            <userList v-if="mode == 3" key="3"></userList>
                            <Dashboard v-if="mode == 4" key="4"></Dashboard>
                        </transition>
                    </div>
                </el-main>
            </el-container>
        </el-container>
        
        <!-- 页脚 -->
        <div class="foot">
            <app-foot></app-foot>
        </div>
    </div>
</template>

<script>
    import AppFoot from '../common/AppFoot.vue'
    import IdleGoods from '../common/IdleGoods.vue'
    import orderList from '../common/orderList.vue'
    import userList from '../common/userList.vue'
    import Dashboard from '../common/Dashboard.vue'

    export default {
        name: "platform-admin",
        components: {
            AppFoot,
            IdleGoods,
            orderList,
            userList,
            Dashboard,
        },
        data(){
            return {
                mode:4, //当前显示的模块，初始值为4（仪表盘）
                admin:{ //管理员信息，包括昵称
                    nickname:'管理员',
                },
            }
        },
        created() { //在组件创建时，从全局状态中获取管理员昵称
            this.admin.nickname=this.$sta.adminName;
        },
        methods: {  //退出登录（管理员）
            logout(){ 
                //调用退出登录接口
                this.$api.loginOut({
                }).then(res => {
                    //退出成功，更新全局状态
                    if(res.status_code === 1){
                        this.$sta.isLogin=false;
                        this.$sta.adminName='';
                        //跳转到管理员登录页面
                        this.$router.push({path:'/login-admin'});
                    }
                }).catch(e => {
                    console.log(e) //捕获错误并打印到控制台
                })
            },
            handleSelect(val){
                //当前菜单项被选中时，更新mode值
                if(this.mode !== val){
                    this.mode = val
                }
            },
        },
    }
</script>

<style scoped>
    .header {
        display: flex;
        align-items: center;
        height: 100%;
        background: linear-gradient(90deg, #1a2b6d 0%, #2a48a9 100%);
        padding: 0 16px;
    }
    
    .app-name {
        display: flex;
        align-items: center;
        width: 220px;
    }
    
    .app-name a {
        text-decoration: none;
        font-size: 18px;
        display: flex;
        align-items: center;
    }
    
    .app-title {
        flex: 1;
        text-align: center;
        font-size: 16px;
        font-weight: 500;
    }
    
    .app-logOut {
        display: flex;
        justify-content: flex-end;
        width: 220px;
    }
    
    .content-wrapper {
        background: #fff;
        border-radius: 4px;
        box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
        padding: 16px;
        min-height: calc(100vh - 164px);
    }
    
    .foot {
        background-color: #001529;
        color: rgba(255, 255, 255, 0.65);
        padding: 0;
        text-align: center;
        height: 48px;
        line-height: 48px;
    }
    
    /* 过渡动画 */
    .fade-transform-leave-active,
    .fade-transform-enter-active {
        transition: all 0.3s;
    }
    
    .fade-transform-enter {
        opacity: 0;
        transform: translateX(-20px);
    }
    
    .fade-transform-leave-to {
        opacity: 0;
        transform: translateX(20px);
    }
    
    /* 菜单项悬停效果 */
    .el-menu-item {
        border-radius: 4px;
        margin: 4px 8px;
        width: auto;
    }
    
    .el-menu-item:hover {
        background-color: #1890ff !important;
        color: #fff !important;
    }
    
    .el-menu-item:hover i {
        color: #fff !important;
    }
    
    .el-menu-item.is-active {
        background-color: #ecf5ff !important;
    }
</style>