<template>
    <div class="header">
        <div class="header-container">
            <div class="app-name">
                <router-link to="/">
                    <img src="../../assets/platformlogo.png" alt="Logo" class="logo-img">
                </router-link>
            </div>
            <div class="search-container">
                <el-input 
                    placeholder="搜索闲置物品..." 
                    v-model="searchValue" 
                    @keyup.enter.native="searchIdle"
                    class="custom-search-input"
                >
                    <el-button 
                        slot="append" 
                        icon="el-icon-search" 
                        @click="searchIdle"
                        class="search-btn"
                    ></el-button>
                </el-input>
            </div>
            <div class="action-buttons">
                <el-button 
                    type="primary" 
                    icon="el-icon-plus" 
                    class="action-btn release-btn"
                    @click="toRelease"
                >发布物品</el-button>
                <el-button 
                    type="default" 
                    icon="el-icon-chat-dot-round" 
                    class="action-btn message-btn"
                    @click="toMessage"
                >消息</el-button>
            </div>
            <router-link v-if="!isLogin" class="login-link" to="/login">
                <el-button type="text" class="login-btn">登录/注册</el-button>
            </router-link>
            <el-dropdown trigger="click" v-else class="user-dropdown">
                <div class="user-info">
                    <div class="user-name">{{nicknameValue?nicknameValue:nickname}}</div>
                    <el-avatar 
                        :src="avatarValue?avatarValue:avatar" 
                        class="user-avatar"
                        :size="40"
                    ></el-avatar>
                </div>
                <el-dropdown-menu slot="dropdown" class="user-menu">
                    <el-dropdown-item class="menu-item">
                        <div @click="toMe" class="menu-content">
                            <i class="el-icon-user"></i>个人中心
                        </div>
                    </el-dropdown-item>
                    <el-dropdown-item divided class="menu-item logout-item">
                        <div @click="loginOut" class="menu-content">
                            <i class="el-icon-switch-button"></i>退出登录
                        </div>
                    </el-dropdown-item>
                </el-dropdown-menu>
            </el-dropdown>
        </div>
    </div>
</template>

<script>
    export default {
        name: 'Header',
        props: ['searchInput','nicknameValue','avatarValue'],
        data() {
            return {
                searchValue: this.searchInput,
                nickname:'登录',
                avatar:'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
                isLogin:false
            };
        },
        created(){
            if(! this.$globalData.userInfo.nickname){
                this.$api.getUserInfo().then(res=>{
                    console.log('Header getUserInfo:',res);
                    if(res.status_code===1){
                        this.nickname=res.data.nickname;
                        this.avatar=res.data.avatar;
                        res.data.signInTime=res.data.signInTime.substring(0,10);
                        this.$globalData.userInfo=res.data;
                        this.isLogin=true;
                    }
                })
            }else {
                this.nickname=this.$globalData.userInfo.nickname;
                this.avatar=this.$globalData.userInfo.avatar;
                this.isLogin=true;
            }
        },
        methods: {
            searchIdle() {
                if ('/search' !== this.$route.path) {
                    this.$router.push({path: '/search', query: {searchValue: this.searchValue}});
                } else {
                    this.$router.replace({path: '/search', query: {searchValue: this.searchValue}});
                    this.$router.go(0);
                }
            },
            toMe() {
                if ('/me' !== this.$route.path) {
                    this.$router.push({path: '/me'});
                }
            },
            toMessage(){
                if ('/message' !== this.$route.path) {
                    this.$router.push({path: '/message'});
                }
            },
            toRelease(){
                if ('/release' !== this.$route.path) {
                    this.$router.push({path: '/release'});
                }
            },
            loginOut(){
                this.$api.logout().then(res=>{
                    if(res.status_code===1){
                        this.$globalData.userInfo={};
                        console.log("login out");
                        if ('/index' === this.$route.path) {
                            this.$router.go(0);
                        }else {
                            this.$router.push({path: '/index'});
                        }
                    }else {
                        this.$message.error('网络或系统异常，退出登录失败！');
                    }
                });
            }
        }
    };
</script>

<style scoped>
    .header {
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        width: 100%;
        height: 115px;
        background: linear-gradient(135deg, #000000 0%,#000000 50%, #0a0a0ae1 100%);
        display: flex;
        justify-content: center;
        border-bottom: 1px solid #1c1d1d;
        box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
        z-index: 1000;
    }

    .header-container {
        width: 1000px;
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 0 15px;
    }

    .logo-img {
        width: 110px;
        height: auto;
        transition: all 0.3s ease;
    }

    .logo-img:hover {
        transform: scale(1.05);
    }

    .search-container {
        width: 380px;
        margin: 0 20px;
    }

    .custom-search-input {
        border-radius: 20px;
        overflow: hidden;
    }

    .custom-search-input /deep/ .el-input__inner {
        border-radius: 20px 0 0 20px;
        border: 1px solid #3b3b3d;
        border-right: none;
        height: 40px;
        padding-left: 20px;
        font-size: 14px;
    }

    .custom-search-input /deep/ .el-input-group__append {
        border-radius: 0 20px 20px 0;
        border: 1px solid #409EFF;
        background: #409EFF;
        color: rgb(41, 40, 40);
    }

    .search-btn {
        padding: 0 15px;
        font-size: 16px;
    }

    .action-buttons {
        display: flex;
        gap: 12px;
    }

    .action-btn {
        border-radius: 20px;
        padding: 10px 18px;
        font-weight: 500;
        transition: all 0.3s ease;
    }

    .release-btn {
        background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
        border: none;
    }

    .release-btn:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 8px rgba(64, 158, 255, 0.3);
    }

    .message-btn {
        border: 1px solid #dcdfe6;
        background: transparent;
        color: #e5e7eb;
    }

    .message-btn:hover {
        color: #409EFF;
        border-color: #409EFF;
        background-color: rgba(64, 158, 255, 0.05);
    }

    .login-link {
        text-decoration: none;
    }

    .login-btn {
        color: #409EFF;
        font-size: 15px;
        font-weight: 500;
        padding: 10px 15px;
    }

    .login-btn:hover {
        color: #337ecc;
    }

    .user-dropdown {
        margin-left: 10px;
    }

    .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        padding: 5px 10px;
        border-radius: 20px;
        transition: all 0.3s ease;
    }

    .user-info:hover {
        background-color: rgba(64, 158, 255, 0.1);
    }

    .user-name {
        font-size: 15px;
        color: #409EFF;
        margin-right: 10px;
        font-weight: 500;
        max-width: 100px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .user-avatar {
        border: 2px solid #e6e6e6;
        transition: all 0.3s ease;
    }

    .user-info:hover .user-avatar {
        border-color: #409EFF;
    }

    .user-menu {
        border-radius: 8px;
        padding: 8px 0;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        border: none;
    }

    .menu-item {
        padding: 0;
        font-size: 14px;
    }

    .menu-content {
        padding: 8px 16px;
        display: flex;
        align-items: center;
    }

    .menu-content i {
        margin-right: 8px;
        font-size: 16px;
    }

    .logout-item .menu-content {
        color: #f56c6c;
    }

    .logout-item .menu-content:hover {
        background-color: rgba(245, 108, 108, 0.08);
    }

    @media (max-width: 1100px) {
        .header-container {
            width: 100%;
            padding: 0 20px;
        }
        
        .search-container {
            width: 300px;
        }
    }
</style>