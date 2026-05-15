<template>
    <div class="layout-root" :class="{ 'dark-mode': isDarkMode }">
        <el-container style="height: 100vh">

            <el-header style="padding: 0;">
                <div class="bg-header">
                    <div class="flex align-center">
                        <img :src="require('@/assets/logo.png')" style="width: 50px; height: 50px;">
                        <span style="margin-left:10px">非遗文化分享平台</span>
                    </div>
                    <div style="display: flex;align-items: center">
                        <el-avatar :size="60" :src="UserInfo.ImageUrls" size="medium">
                            <img :src="require('@/assets/全局头像.png')" />
                        </el-avatar>
                        <div style="margin-left:10px">
                            <el-dropdown>
                                <span class="el-dropdown-link" style="color:white">
                                    {{ UserInfo.Name }}<i class="el-icon-arrow-down el-icon--right"></i>
                                </span>
                                <el-dropdown-menu slot="dropdown">
                                    <el-dropdown-item>
                                        <div @click="ToPath('/Admin/UserPerson')">个人信息</div>
                                    </el-dropdown-item>
                                    <el-dropdown-item>
                                        <div @click="ToPath('/Admin/PasswordEdit')">修改密码</div>
                                    </el-dropdown-item>
                                    <el-dropdown-item>
                                        <div @click="LoginOut()">退出</div>
                                    </el-dropdown-item>
                                </el-dropdown-menu>
                            </el-dropdown>
                        </div>
                    </div>
                </div>
            </el-header>

            <el-container>
                <!-- 左侧菜单 -->
                <div class="custom-menu">
                    <!-- 用户与店铺管理（保留） -->
                    <div class="menu-group">
                        <div class="menu-title">
                            <i class="el-icon-user"></i>
                            <span>用户与店铺</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/UserList' }"
                            @click="ToPath('/Admin/UserList')">
                            <i class="el-icon-user-solid"></i>
                            <span>用户信息</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/ShopEdit' }"
                            @click="ToPath('/Admin/ShopEdit')">
                            <i class="el-icon-shop"></i>
                            <span>店铺信息</span>
                        </div>
                    </div>

                    <!-- 非遗周边管理（删除库存记录、库存预警，保留分类和维护） -->
                    <div class="menu-group">
                        <div class="menu-title">
                            <i class="el-icon-goods"></i>
                            <span>非遗周边管理</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/GoodTypeList' }"
                            @click="ToPath('/Admin/GoodTypeList')">
                            <i class="el-icon-collection"></i>
                            <span>非遗周边分类</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/GoodList' }"
                            @click="ToPath('/Admin/GoodList')">
                            <i class="el-icon-shopping-bag-1"></i>
                            <span>非遗周边维护</span>
                        </div>
                    </div>

                    <!-- 订单管理（保留） -->
                    <div class="menu-group">
                        <div class="menu-title">
                            <i class="el-icon-document"></i>
                            <span>订单管理</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/OrderInfoList' }"
                            @click="ToPath('/Admin/OrderInfoList')">
                            <i class="el-icon-tickets"></i>
                            <span>商家订单</span>
                        </div>
                    </div>

                    <!-- 文章管理（删除文章统计、文章综合分析，保留类型和信息） -->
                    <div class="menu-group">
                        <div class="menu-title">
                            <i class="el-icon-chat-dot-square"></i>
                            <span>文章管理</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/TopicTypeList' }"
                            @click="ToPath('/Admin/TopicTypeList')">
                            <i class="el-icon-collection-tag"></i>
                            <span>文章类型</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/TopicList' }"
                            @click="ToPath('/Admin/TopicList')">
                            <i class="el-icon-chat-line-square"></i>
                            <span>文章信息</span>
                        </div>
                    </div>

                    <!-- 非遗文化管理（删除传人，保留类别和文化） -->
                    <div class="menu-group">
                        <div class="menu-title">
                            <i class="el-icon-collection"></i>
                            <span>非遗文化管理</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/CulturalTypeList' }"
                            @click="ToPath('/Admin/CulturalTypeList')">
                            <i class="el-icon-folder"></i>
                            <span>非遗文化类别</span>
                        </div>
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/CulturalList' }"
                            @click="ToPath('/Admin/CulturalList')">
                            <i class="el-icon-reading"></i>
                            <span>非遗文化</span>
                        </div>
                    </div>

                    <!-- 系统通知（保留） -->
                    <div class="menu-group">
                        <div class="menu-item" :class="{ active: $route.path === '/Admin/SysNoticeList' }"
                            @click="ToPath('/Admin/SysNoticeList')">
                            <i class="el-icon-bell"></i>
                            <span>系统通知</span>
                        </div>
                    </div>
                </div>

                <el-main class="admin-main">
                    <el-breadcrumb separator-class="el-icon-arrow-right" class="margin-bottom-xs">
                        <el-breadcrumb-item v-for="(item, index) in breadList" :key="index" :to="item.path">{{
                            item.meta.title
                        }}</el-breadcrumb-item>
                    </el-breadcrumb>

                    <transition>
                        <router-view></router-view>
                    </transition>
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script>
import { adminRouters } from "@/router/index";
import { mapGetters } from "vuex";
export default {
    name: 'Layout',
    data() {
        return {
            routerMenu: [],
            breadList: [],
            isDarkMode: false // 新增夜间模式标识，与前台保持一致
        }
    },
    computed: {
        ...mapGetters([
            'Token', 'UserInfo', 'RoleType', 'RoleTypeFormat', 'HasUserInfo', 'ColumnType', "UserId"
        ])
    },
    watch: {
        $route() {
            this.getBreadcrumb();
        },
    },
    created() {
        this.routerMenu = adminRouters;
        this.getBreadcrumb();
        // 从本地存储读取主题模式，实现持久化
        const savedTheme = localStorage.getItem('pageThemeMode')
        if (savedTheme === 'dark') {
            this.isDarkMode = true
        }
    },
    methods: {
        //跳转
        async ToPath(url) {
            this.$router.push({
                path: url
            })
        },
        async LoginOut() {
            await this.$store.dispatch('Logout')
            window.location.reload('/Login')
        },
        isHome(route) {
            return route.path === "/Admin";
        },
        getBreadcrumb() {
            let matched = this.$route.matched;
            if (!this.isHome(matched[0])) {
                matched = [{ path: "/Admin", meta: { title: "控制台" } }].concat(matched);
            }
            this.breadList = matched;
        }
    }
}
</script>

<style scoped>
/* 根容器：新增主题切换基础样式 */
.layout-root {
  width: 100%;
  min-height: 100vh;
  transition: background-color 0.3s ease-in-out;
}

/* 夜间模式根容器背景 */
.layout-root.dark-mode {
  background-color: #1f1f2e;
}

/* 左侧菜单样式 */
.custom-menu {
    width: 220px;
    height: calc(100vh - 60px);
    background: #ffffff;
    border-right: 1px solid #e0e0e0; /* 替换原红色系边框 */
    overflow-y: auto;
    overflow-x: hidden;
    padding: 10px 0;
    box-shadow: 1px 0 4px rgba(139, 69, 19, 0.05); /* 替换阴影颜色为黄棕色系 */
    transition: background-color 0.3s ease-in-out, border-color 0.3s ease-in-out;
}

/* 夜间模式左侧菜单样式 */
.layout-root.dark-mode .custom-menu {
  background-color: #2c2c44;
  border-right-color: #4a4a6a;
  box-shadow: 1px 0 4px rgba(166, 124, 82, 0.05);
}

/* 菜单组样式 */
.menu-group {
    padding: 8px 0;
    border-bottom: 1px solid #f9f6f0; /* 替换原红色系分隔线 */
    transition: all 0.3s ease;
}

/* 夜间模式菜单组分隔线 */
.layout-root.dark-mode .menu-group {
  border-bottom-color: #383858;
}

.menu-group:hover {
    background: #f9f6f0; /* 替换原红色系hover背景 */
    transform: translateX(5px);
}

/* 夜间模式菜单组hover背景 */
.layout-root.dark-mode .menu-group:hover {
  background: #383858;
}

/* 菜单组标题 */
.menu-title {
    padding: 10px 15px;
    color: #8B4513; /* 主色：黄棕色，替换原#96292A */
    font-size: 15px;
    font-weight: bold;
    display: flex;
    align-items: center;
    transition: all 0.3s ease;
}

/* 夜间模式菜单标题颜色 */
.layout-root.dark-mode .menu-title {
  color: #a67c52; /* 夜间模式亮黄棕色 */
}

.menu-title i {
    margin-right: 8px;
    font-size: 18px;
    color: #8B4513; /* 主色：黄棕色 */
    transition: all 0.3s ease;
}

/* 夜间模式菜单标题图标颜色 */
.layout-root.dark-mode .menu-title i {
  color: #a67c52;
}

/* 菜单项样式 */
.menu-item {
    padding: 12px 15px 12px 25px;
    display: flex;
    align-items: center;
    cursor: pointer;
    font-size: 15px;
    color: #8B4513; /* 主色：黄棕色 */
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    position: relative;
    overflow: hidden;
}

/* 夜间模式菜单项文字颜色 */
.layout-root.dark-mode .menu-item {
  color: #a67c52;
}

.menu-item:hover {
    background: #f9f6f0; /* 替换原红色系hover背景 */
    color: #6d360f; /* 加深黄棕色，替换原#96292A */
    padding-left: 35px;
    transform: translateX(5px);
}

/* 夜间模式菜单项hover样式 */
.layout-root.dark-mode .menu-item:hover {
  background: #383858;
  color: #c99a6c; /* 高亮黄棕色 */
}

.menu-item:hover i {
    color: #6d360f; /* 加深黄棕色 */
    transform: scale(1.2);
}

/* 夜间模式菜单项hover图标颜色 */
.layout-root.dark-mode .menu-item:hover i {
  color: #c99a6c;
}

.menu-item.active {
    background: #f9f6f0; /* 替换原红色系激活背景 */
    color: #6d360f; /* 加深黄棕色 */
    font-weight: 600;
    position: relative;
}

/* 夜间模式菜单项激活样式 */
.layout-root.dark-mode .menu-item.active {
  background: #383858;
  color: #c99a6c;
}

.menu-item.active::before {
    content: '';
    position: absolute;
    left: 0;
    top: 0;
    height: 100%;
    width: 4px;
    background: linear-gradient(to bottom, #8B4513, #6d360f); /* 黄棕色渐变，替换原红色渐变 */
    transform: scaleY(1);
    transition: transform 0.3s ease;
}

/* 夜间模式激活状态左侧线条 */
.layout-root.dark-mode .menu-item.active::before {
  background: linear-gradient(to bottom, #a67c52, #c99a6c);
}

.menu-item.active::after {
    content: '';
    position: absolute;
    right: 0;
    top: 0;
    height: 100%;
    width: 4px;
    background: linear-gradient(to bottom, #8B4513, #6d360f); /* 黄棕色渐变 */
}

/* 夜间模式激活状态右侧线条 */
.layout-root.dark-mode .menu-item.active::after {
  background: linear-gradient(to bottom, #a67c52, #c99a6c);
}

.menu-item i {
    margin-right: 10px;
    font-size: 18px;
    color: #8B4513; /* 主色：黄棕色 */
    transition: all 0.3s ease;
}

/* 夜间模式菜单项图标颜色 */
.layout-root.dark-mode .menu-item i {
  color: #a67c52;
}

.menu-item.active i {
    color: #6d360f; /* 加深黄棕色 */
}

/* 夜间模式激活状态图标颜色 */
.layout-root.dark-mode .menu-item.active i {
  color: #c99a6c;
}

/* 滚动条样式 */
.custom-menu::-webkit-scrollbar {
    width: 6px;
}

.custom-menu::-webkit-scrollbar-thumb {
    background: #8B4513; /* 主色：黄棕色，替换原#96292A */
    border-radius: 4px;
    transition: all 0.3s ease;
}

/* 夜间模式滚动条滑块 */
.layout-root.dark-mode .custom-menu::-webkit-scrollbar-thumb {
  background: #a67c52;
}

.custom-menu::-webkit-scrollbar-thumb:hover {
    background: #6d360f; /* 加深黄棕色，替换原rgba(150,41,42,0.8) */
}

/* 夜间模式滚动条滑块hover */
.layout-root.dark-mode .custom-menu::-webkit-scrollbar-thumb:hover {
  background: #c99a6c;
}

.custom-menu::-webkit-scrollbar-track {
    background: #f9f6f0; /* 替换原#fff5f5 */
    border-radius: 4px;
}

/* 夜间模式滚动条轨道 */
.layout-root.dark-mode .custom-menu::-webkit-scrollbar-track {
  background: #383858;
}

/* 保持原有样式，修改背景色和过渡 */
.admin-main {
    height: calc(100vh - 60px) !important;
    width: calc(100% - 220px) !important;
    background: #f5f5f5; /* 替换原#fefafa，与前台保持一致 */
    transition: background-color 0.3s ease-in-out;
}

/* 夜间模式主内容区背景 */
.layout-root.dark-mode .admin-main {
  background: #1f1f2e;
}

/* 头部背景样式补充（与前台配色统一） */
.bg-header {
  background-color: #8B4513; /* 主色：黄棕色，替换原红色背景 */
  color: #ffffff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
  transition: background-color 0.3s ease-in-out;
}

/* 夜间模式头部背景 */
.layout-root.dark-mode .bg-header {
  background-color: #a67c52;
}

/* 面包屑样式补充（与前台配色统一） */
.margin-bottom-xs {
  margin-bottom: 10px;
  color: #8B4513;
  transition: color 0.3s ease-in-out;
}

.layout-root.dark-mode .margin-bottom-xs {
  color: #a67c52;
}

.layout-root.dark-mode .el-breadcrumb__item a {
  color: #a67c52 !important;
}

.layout-root.dark-mode .el-breadcrumb__item:last-child .el-breadcrumb__inner {
  color: #c99a6c !important;
}

/* 动画效果 */
@keyframes slideIn {
    from {
        transform: translateX(-100%);
        opacity: 0;
    }
    to {
        transform: translateX(0);
        opacity: 1;
    }
}

.menu-group {
    animation: slideIn 0.3s ease-out forwards;
}

/* 菜单组延迟动画（对应剩余菜单组，调整延迟顺序） */
.menu-group:nth-child(1) {
    animation-delay: 0.1s;
}

.menu-group:nth-child(2) {
    animation-delay: 0.2s;
}

.menu-group:nth-child(3) {
    animation-delay: 0.3s;
}

.menu-group:nth-child(4) {
    animation-delay: 0.4s;
}

.menu-group:nth-child(5) {
    animation-delay: 0.5s;
}

.menu-group:nth-child(6) {
    animation-delay: 0.6s;
}
</style>