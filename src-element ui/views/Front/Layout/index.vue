<template>
  <div class="layout-root" :class="{ 'dark-mode': isDarkMode }">
    <el-container class="layout-container">
      <!-- 头部导航：优化布局，合并标题与首页，合理分配按钮位置 -->
      <el-header class="custom-header">
        <div class="header-wrap">
          <!-- Logo+标题区域：标题可跳转首页，合并原平台首页功能 -->
          <div class="logo-title-area" @click="ToPath('/Front/Home')" style="cursor: pointer;">
            <img style="height: 50px;object-fit: contain;" :src="require('@/assets/logo.png')">
            <div class="site-title">
              <span class="main-title">非遗文化分享平台</span>
            </div>
          </div>

          <!-- 核心导航与右侧功能区：分离布局，避免拥挤 -->
          <div class="nav-function-wrapper">
            <!-- 左侧核心导航项（移除原平台首页，修复空菜单bug） -->
            <el-menu
              :default-active="activePath"
              class="main-nav"
              mode="horizontal"
              background-color="transparent"
              border-bottom="none"
            >
              <el-menu-item
                v-for="menu in navMenus"
                :key="menu.path"
                :index="menu.path"
                @click="ToPath(menu.path)"
                class="nav-item"
              >
                {{ menu.name }}
              </el-menu-item>
            </el-menu>

            <!-- 右侧功能按钮组：独立布局，横向排列，合理间距 -->
            <div class="right-function-group">
              <!-- 系统通知 -->
              <el-button 
                type="text" 
                @click="ToPath('/Front/SysNoticeList')"
                class="function-btn"
                icon="el-icon-bell-solid"
              >
                系统通知
              </el-button>

              <!-- 我的购物车：仅登录用户可见 -->
              <el-button 
                type="text" 
                class="function-btn"
                v-if="Token && RoleType == '用户'"
                icon="el-icon-shopping-cart-full"
              >
                <router-link :to="{ path: '/Front/BuyCard' }" class="cart-link">我的购物车</router-link>
              </el-button>

              <!-- 联系客服：仅登录用户可见 -->
              <el-button 
                type="text" 
                @click="" 
                v-if="Token"
                class="function-btn"
                icon="el-icon-chat-dot-round"
              >
                联系客服
              </el-button>

              <!-- 退出登录：仅登录用户可见 -->
              <el-button 
                type="text" 
                @click="LoginOut()" 
                v-if="Token"
                class="function-btn logout-btn"
                icon="el-icon-switch-button"
              >
                退出
              </el-button>

              <!-- 注册：未登录可见 -->
              <el-button 
                type="text" 
                @click="ToRegister()" 
                v-if="!Token"
                class="function-btn register-btn"
                icon="el-icon-user-plus"
              >
                注册
              </el-button>

              <!-- 登录：未登录可见 -->
              <el-button 
                type="text" 
                @click="ToLogin()" 
                v-if="!Token"
                class="function-btn login-btn"
                icon="el-icon-user"
              >
                登录
              </el-button>

              <!-- 用户中心：仅登录用户可见，最右侧 -->
              <el-button 
                type="text" 
                @click="ToPath('/Front/PersonCenter')"
                v-if="Token && RoleType == '用户'"
                class="function-btn user-center-btn"
                icon="el-icon-user-circle"
              >
                {{ UserInfo.UserName }}
              </el-button>
            </div>
          </div>
        </div>
      </el-header>

      <!-- 头部占位：高度与导航匹配 -->
      <div class="header-placeholder"></div>

      <!-- 面包屑导航 -->
      <div class="bread-mod" style="z-index:9;">
        <div class="x-wrap">
          <div class="bread-item"><a @click="ToPath('/Front/Home')">首页</a></div>
          <div class="bread-item">
            <a @click="ToPath(currentBreadPath)">{{ currentBreadName }}</a>
          </div>
        </div>
      </div>

      <!-- 主内容区 -->
      <el-main class="custom-main">
        <router-view v-slot="{ Component }">
          <div class="content-wrapper">
            <!-- 自动检测轮播图组件并开启自动播放 -->
            <component
              :is="Component"
              v-if="Component"
              :key="$route.fullPath"
              ref="pageComponent"
            />
          </div>
        </router-view>
      </el-main>

      <!-- 底部间距 -->
      <div class="footer-gap"></div>

      <!-- 底部组件：传递isDarkMode状态，移除多余插槽内容 -->
      <Footer class="custom-footer" :isDarkMode="isDarkMode" />

      <!-- 悬浮功能按钮组：统一包裹回到顶部和主题切换按钮 -->
      <div class="float-btn-group">
        <!-- 日间/夜间模式切换按钮 -->
        <div 
          class="theme-switch-btn" 
          @click="toggleThemeMode"
          :class="{ 'dark-active': isDarkMode }"
          title="切换日间/夜间模式"
        >
          <i class="el-icon-moon" v-if="!isDarkMode"></i>
          <i class="el-icon-sunny" v-if="isDarkMode"></i>
        </div>

        <!-- 回到顶部按钮 -->
        <div 
          class="back-to-top" 
          :class="{ 'show': isShowBackTop }"
          @click="handleBackToTop"
          title="回到顶部"
        >
          <i class="el-icon-top"></i>
          <span>回到顶部</span>
        </div>
      </div>
    </el-container>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import Footer from "./Footer.vue"

export default {
  name: "HomeLayout",
  computed: {
    ...mapGetters([
      'Token', 'UserInfo', 'RoleType', 'HasUserInfo', 'ColumnType', "UserId"
    ]),
    // 动态获取当前激活的导航路径
    activePath() {
      return this.$route.path || '/Front/Home'
    },
    // 导航菜单配置化（移除空菜单项，修复bug）
    navMenus() {
      return [
        { path: '/Front/CulturalList', name: '非遗文化' },
        { path: '/Front/GoodList', name: '非遗周边' },     
        { path: '/Front/TopicList', name: '交流论坛' }
      ]
    },
    // 当前面包屑路径
    currentBreadPath() {
      return this.$route.path || '/Front/Home'
    },
    // 当前面包屑名称
    currentBreadName() {
      const matchMenu = this.navMenus.find(menu => menu.path === this.$route.path)
      return matchMenu ? matchMenu.name : '首页'
    },
    // 判断是否显示回到顶部按钮
    isShowBackTop() {
      return this.scrollTop > 300 // 滚动距离超过300px时显示
    }
  },
  data() {
    return {
      scrollTop: 0, // 记录滚动距离
      isDarkMode: false // 夜间模式标识，默认日间模式
    }
  },
  components: {
    Footer
  },
  mounted() {
    // 页面加载后，自动开启轮播图自动播放
    this.setCarouselAutoPlay()
    // 路由切换时，重新检测轮播图
    this.$router.afterEach(() => {
      this.$nextTick(() => {
        this.setCarouselAutoPlay()
      })
    })
    // 监听滚动事件，更新滚动距离
    window.addEventListener('scroll', this.handleScroll)

    // 从本地存储读取主题模式（持久化保存）
    const savedTheme = localStorage.getItem('pageThemeMode')
    if (savedTheme === 'dark') {
      this.isDarkMode = true
    }
  },
  beforeDestroy() {
    // 移除滚动监听，防止内存泄漏
    window.removeEventListener('scroll', this.handleScroll)
  },
  methods: {
    // 前往登录
    ToLogin() {
      this.$router.push({ path: "/Login" })
    },
    // 前往注册
    ToRegister() {
      this.$router.push({ path: "/Register" })
    },
    // 退出
    async LoginOut() {
      await this.$store.dispatch('Logout')
      this.$router.push({ path: "/Login" })
    },
    // 跳转
    async ToPath(url) {
      this.$router.push({ path: url })
    },
    // 跳转到用户信息
    async ToUserInfo() {
      this.$router.push({ path: "/Front/UserPerson" })
    },
    // 跳转到修改密码
    async ToEditPassword() {
      this.$router.push({ path: "/Front/PasswordEdit" })
    },
    // 返回上一个页面
    goBack() {
      this.$router.go(-1)
    },
    // 联系客服
    async Wechat() {
      if (this.Token) {
        await this.$Post("/WechatCollection/InsertWechatCollection", {
          SelfUserId: this.UserId,
          OtherUserId: 1
        });
        this.$router.push({
          path: "/Front/Wechat",
          query: { OtherUserId: 1 }
        })
      } else {
        this.$message.error("请先登录再操作");
      }
    },
    // 自动设置轮播图自动播放
    setCarouselAutoPlay() {
      setTimeout(() => {
        const carousels = document.querySelectorAll('.el-carousel')
        carousels.forEach(carousel => {
          const vueInstance = carousel.__vue__ || carousel._vue
          if (vueInstance) {
            vueInstance.autoplay = true
            vueInstance.interval = 3000
            vueInstance.indicatorPosition = 'bottom'
          }
        })

        if (this.$refs.pageComponent && typeof this.$refs.pageComponent.setAutoPlay === 'function') {
          this.$refs.pageComponent.setAutoPlay(true)
        }
      }, 500)
    },
    // 监听滚动事件
    handleScroll() {
      // 获取当前滚动距离
      this.scrollTop = window.pageYOffset || document.documentElement.scrollTop || document.body.scrollTop
    },
    // 回到顶部功能实现
    handleBackToTop() {
      // 平滑滚动到顶部
      const scrollToTop = () => {
        const currentScroll = window.pageYOffset || document.documentElement.scrollTop
        if (currentScroll > 0) {
          window.requestAnimationFrame(scrollToTop)
          window.scrollTo(0, currentScroll - Math.max(1, Math.floor(currentScroll / 10)))
        }
      }
      scrollToTop()
    },
    // 切换日间/夜间模式
    toggleThemeMode() {
      this.isDarkMode = !this.isDarkMode
      // 持久化保存主题模式到本地存储
      localStorage.setItem('pageThemeMode', this.isDarkMode ? 'dark' : 'light')
    }
  }
}
</script>

<style scoped>
/* 根容器：整体样式重置，贴近非遗官网素雅风格 */
.layout-root {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: "Microsoft YaHei", "SimSun", Arial, Tahoma, sans-serif;
  position: relative;
  transition: background-color 0.3s ease-in-out;
}

/* 夜间模式根容器样式 */
.layout-root.dark-mode {
  background-color: #1f1f2e;
  color: #e0e0e0;
}

.layout-container {
  width: 100%;
  height: 100%;
}

/* 头部导航：优化高度，避免过高导致拥挤 */
.custom-header {
  background-color: #ffffff;
  width: 100%;
  position: fixed;
  top: 0;
  left: 0;
  z-index: 1000;
  border-bottom: 2px solid #8B4513;
  padding: 0 !important;
  height: 80px !important;
  transition: background-color 0.3s ease-in-out, border-color 0.3s ease-in-out;
}

/* 夜间模式头部样式 */
.layout-root.dark-mode .custom-header {
  background-color: #2c2c44;
  border-bottom-color: #a67c52;
}

/* 头部整体布局：弹性分配空间 */
.header-wrap {
  width: 98%;
  max-width: 1920px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

/* Logo+标题区域：合并为可点击区域，实现首页跳转 */
.logo-title-area {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 10px;
}

/* 站点标题样式 */
.site-title {
  display: flex;
  align-items: center;
}

.main-title {
  font-weight: bold;
  font-size: 18px;
  color: #8B4513;
  transition: color 0.3s ease-in-out;
}

.layout-root.dark-mode .main-title {
  color: #a67c52;
}

/* 导航与功能包装器：弹性布局，分离左侧导航和右侧功能 */
.nav-function-wrapper {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex: 1;
  gap: 30px;
}

/* 左侧核心导航样式：简化样式，减少间距 */
.main-nav {
  height: 80px !important;
  border-bottom: none !important;
  display: flex;
  align-items: center;
  background-color: transparent !important;
}

/* 导航项样式：修复样式冲突，默认黄棕色，夜间模式优化 */
.nav-item {
  height: 80px !important;
  padding: 0 18px !important;
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #8B4513 !important; /* 黄棕色默认状态 */
  background-color: transparent !important;
  border: none !important;
  position: relative;
  white-space: nowrap;
  transition: all 0.3s ease-in-out;
}

/* 夜间模式导航项样式：提高对比度，确保清晰 */
.layout-root.dark-mode .nav-item {
  color: #a67c52 !important; /* 亮黄棕色，适配深色背景 */
}

/* 导航项hover状态 */
.nav-item:hover {
  background-color: #f9f6f0 !important;
  color: #6d360f !important; /* 加深黄棕色 */
}

.layout-root.dark-mode .nav-item:hover {
  background-color: #383858 !important;
  color: #c99a6c !important; /* 更亮的黄棕色 */
}

/* 导航项激活状态 */
.nav-item.is-active {
  color: #6d360f !important;
}

.layout-root.dark-mode .nav-item.is-active {
  color: #c99a6c !important;
}

/* 激活状态下划线 */
.nav-item.is-active::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 25px;
  height: 3px;
  background-color: #8B4513;
  transition: background-color 0.3s ease-in-out;
}

.layout-root.dark-mode .nav-item.is-active::after {
  background-color: #a67c52;
}

/* 右侧功能按钮组：横向排列，合理间距 */
.right-function-group {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-right: 10px;
  flex-wrap: nowrap;
}

/* 功能按钮样式：统一样式，简化外观 */
.function-btn {
  font-size: 13px;
  padding: 8px 12px !important;
  border-radius: 4px;
  white-space: nowrap;
  display: flex;
  align-items: center;
  gap: 4px;
  color: #8B4513 !important; /* 黄棕色统一风格 */
}

/* 夜间模式功能按钮样式 */
.layout-root.dark-mode .function-btn {
  color: #a67c52 !important;
}

/* 购物车链接样式 */
.cart-link {
  color: inherit;
  text-decoration: none;
  display: flex;
  align-items: center;
  width: 100%;
  height: 100%;
}

/* 头部占位：匹配导航栏高度 */
.header-placeholder {
  height: 80px;
  width: 100%;
}

/* 面包屑导航样式 */
.bread-mod {
  width: 95%;
  max-width: 1600px;
  margin: 0 auto;
  padding: 12px 0;
  font-size: 13px;
  color: #8B4513;
  border-bottom: 1px dashed #e0e0e0;
  transition: color 0.3s ease-in-out, border-color 0.3s ease-in-out;
}

.layout-root.dark-mode .bread-mod {
  color: #a67c52;
  border-bottom-color: #4a4a6a;
}

.x-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.bread-item {
  display: flex;
  align-items: center;
}

.bread-item a {
  color: #8B4513;
  text-decoration: none;
  transition: color 0.3s ease-in-out;
}

.layout-root.dark-mode .bread-item a {
  color: #a67c52;
}

.bread-item a:hover {
  color: #6d360f;
  text-decoration: underline;
}

.layout-root.dark-mode .bread-item a:hover {
  color: #c99a6c;
  text-decoration: underline;
}

.bread-item:not(:last-child)::after {
  content: ">";
  margin-left: 8px;
  color: #8B4513;
  transition: color 0.3s ease-in-out;
}

.layout-root.dark-mode .bread-item:not(:last-child)::after {
  color: #a67c52;
}

/* 主内容区样式 */
.custom-main {
  width: 95%;
  max-width: 1600px;
  margin: 0 auto;
  min-height: calc(100vh - 80px - 60px - 20px - 40px);
  padding: 25px 0 0 0 !important;
  overflow: hidden;
}

.content-wrapper {
  width: 100%;
  background-color: #ffffff;
  padding: 30px;
  box-sizing: border-box;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  transition: background-color 0.3s ease-in-out, border-color 0.3s ease-in-out;
}

.layout-root.dark-mode .content-wrapper {
  background-color: #2c2c44;
  border-color: #4a4a6a;
}

/* 底部间距 */
.footer-gap {
  height: 20px;
  width: 100%;
}

/* 底部组件样式：参考非遗官网 */
.custom-footer {
  width: 95%;
  max-width: 1600px;
  margin: 0 auto;
  padding: 30px 0;
  border-top: 1px solid #e0e0e0;
  color: #666;
  font-size: 12px;
  text-align: center;
  transition: color 0.3s ease-in-out, border-color 0.3s ease-in-out;
}

.layout-root.dark-mode .custom-footer {
  color: #aaa;
  border-top-color: #4a4a6a;
}

/* 悬浮功能按钮组：统一包裹回到顶部和主题切换按钮 */
.float-btn-group {
  position: fixed;
  right: 30px;
  bottom: 50px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  z-index: 999;
}

/* 日间/夜间模式切换按钮：修复样式冲突 */
.theme-switch-btn {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #ffffff;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 20px;
  color: #8B4513;
  transition: all 0.3s ease-in-out;
}

/* 夜间模式切换按钮激活状态 */
.theme-switch-btn.dark-active {
  background-color: #2c2c44;
  border-color: #4a4a6a;
  color: #a67c52;
}

.theme-switch-btn:hover {
  background-color: #f9f6f0;
  border-color: #8B4513;
  color: #6d360f;
}

.theme-switch-btn.dark-active:hover {
  background-color: #383858;
  border-color: #a67c52;
  color: #c99a6c;
}

/* 回到顶部按钮样式 */
.back-to-top {
  width: 50px;
  height: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #ffffff;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s ease-in-out;
  z-index: 999;
  color: #8B4513;
  font-size: 12px;
}

.layout-root.dark-mode .back-to-top {
  background-color: #2c2c44;
  border-color: #4a4a6a;
  color: #a67c52;
}

.back-to-top.show {
  opacity: 1;
  visibility: visible;
}

.back-to-top:hover {
  background-color: #f9f6f0;
  border-color: #8B4513;
  color: #6d360f !important;
}

.layout-root.dark-mode .back-to-top:hover {
  background-color: #383858;
  border-color: #a67c52;
  color: #c99a6c !important;
}

.back-to-top i {
  font-size: 18px;
  margin-bottom: 5px;
}

/* 响应式适配：小屏幕优化，确保按钮正常显示 */
@media (max-width: 1200px) {
  .function-btn {
    font-size: 12px;
    padding: 6px 10px !important;
  }
  .nav-item {
    padding: 0 15px !important;
    font-size: 13px;
  }
}

@media (max-width: 992px) {
  .header-wrap {
    width: 95%;
    gap: 15px;
  }
  .right-function-group {
    gap: 5px;
  }
  .function-btn {
    padding: 6px 8px !important;
  }
}

@media (max-width: 768px) {
  .float-btn-group {
    right: 15px;
    bottom: 30px;
  }

  .theme-switch-btn {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }

  .back-to-top {
    width: 40px;
    height: 50px;
  }

  .back-to-top span {
    display: none;
  }

  .back-to-top i {
    margin-bottom: 0;
    font-size: 16px;
  }

  .header-wrap {
    flex-wrap: wrap;
    padding: 10px 0;
  }

  .logo-title-area {
    width: 100%;
    justify-content: center;
    margin-bottom: 10px;
  }

  .nav-function-wrapper {
    width: 100%;
    gap: 15px;
    flex-wrap: wrap;
    justify-content: center;
  }

  .main-nav {
    overflow-x: auto;
    padding-bottom: 5px;
    width: 100%;
    justify-content: center;
  }

  .nav-item {
    padding: 0 10px !important;
    font-size: 12px;
    height: 40px !important;
  }

  .right-function-group {
    width: 100%;
    justify-content: center;
    flex-wrap: wrap;
    gap: 8px;
  }

  .custom-header {
    height: auto !important;
  }

  .header-placeholder {
    height: 120px;
  }

  .custom-main {
    width: 95%;
    padding: 15px 0 0 0 !important;
    min-height: calc(100vh - 120px - 60px - 20px - 40px);
  }

  .content-wrapper {
    padding: 15px;
  }

  .footer-info {
    font-size: 11px;
  }
}

@media (max-width: 480px) {
  .site-title {
    font-size: 14px;
  }

  .main-title {
    font-size: 16px;
  }

  .header-placeholder {
    height: 100px;
  }

  .custom-main {
    min-height: calc(100vh - 100px - 60px - 20px - 40px);
  }
}
</style>