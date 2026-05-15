<template>
  <el-footer class="footer" :class="{ 'dark-mode': isDarkMode }">
    <div class="footer-content">
      <!-- 页脚主要内容区域（删除左侧Logo和简介栏，优化剩余布局） -->
      <div class="footer-main">
        <!-- 快速导航链接 -->
        <div class="footer-section">
          <h4>快速导航</h4>
          <ul>
            <li><span @click="ToPath('/Front/Home')">首页</span></li>
            <li><span @click="ToPath('/Front/CulturalList')">非遗文化</span></li>
            <li><span @click="ToPath('/Front/GoodList')">非遗周边</span></li>
            <li><span @click="ToPath('/Front/TopicList')">交流论坛</span></li>
          </ul>
        </div>

        <!-- 资源中心 -->
        <div class="footer-section">
          <h4>资源中心</h4>
          <ul>
            <li><span>政策法规</span></li>
            <li><span>下载中心</span></li>
            <li><span>研究成果</span></li>
            <li><span>专家智库</span></li>
          </ul>
        </div>

        <!-- 联系方式（修复文字歪斜问题） -->
        <div class="footer-section contact-section">
          <h4>联系我们</h4>
          <ul class="contact-info">
            <li><i class="el-icon-location"></i><span>地址：广西玉林博白南城736号</span></li>
            <li><i class="el-icon-phone"></i><span>电话：15177537359</span></li>
            <li><i class="el-icon-message"></i><span>邮箱：yangoucai@123.com</span></li>
          </ul>
        </div>
      </div>

      <!-- 社交媒体图标 -->
      <div class="social-media">
        <span class="social-icon"><i class="el-icon-platform-eleme"></i></span>
        <span class="social-icon"><i class="el-icon-chat-dot-round"></i></span>
        <span class="social-icon"><i class="el-icon-connection"></i></span>
      </div>

      <!-- 底部版权信息 -->
      <div class="bottom-bar">
        <div class="copyright">
          <span>© 2024 非遗文化分享平台 版权所有</span>
          <span class="divider">|</span>
          <span>Copyright©2018 中国非物质文化遗产网</span>
        </div>
        <div class="extra-links">
          <span>隐私政策</span>
          <span class="divider">|</span>
          <span>使用条款</span>
          <span class="divider">|</span>
          <span>网站地图</span>
        </div>
      </div>
    </div>
  </el-footer>
</template>

<script>
export default {
  name: 'Footer',
  props: {
    // 接收父组件（首页）传递的夜间模式状态，实现同步切换
    isDarkMode: {
      type: Boolean,
      default: false
    }
  },
  methods: {
    // 跳转方法，与父组件保持一致
    async ToPath(url) {
      // 通过$emit通知父组件进行跳转（保持组件解耦）
      this.$emit('to-path', url);
      // 若组件可直接访问路由实例，也可直接使用以下代码：
      // this.$router.push({ path: url });
    }
  },
  // 监听isDarkMode变化，确保夜间模式实时同步（修复切换失败问题）
  watch: {
    isDarkMode(newVal) {
      // 强制触发组件重新渲染，确保样式类生效
      this.$forceUpdate();
    }
  }
}
</script>

<style scoped>
/* 底部容器基础样式（默认日间模式：黄棕色系，缩短整体长度） */
.footer {
  background-color: #D2B48C !important; /* 强制生效，修复样式覆盖问题 */
  padding: 25px 0 15px;
  color: #5A3E2B !important;
  min-height: 320px;
  max-width: 100%;
  transition: all 0.3s ease !important; /* 强制过渡效果生效 */
  border: none !important; /* 清除el-footer默认边框干扰 */
}

/* 夜间模式样式（强制生效，修复切换失败问题） */
.footer.dark-mode {
  background-color: #2C2416 !important;
  color: #E8D4B9 !important;
  transition: all 0.3s ease !important;
}

/* 内容容器样式 */
.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 主要内容区域布局（删除左侧栏目后，优化间距适配） */
.footer-main {
  display: flex;
  justify-content: space-between;
  margin-bottom: 18px;
  gap: 30px;
  align-items: flex-start; /* 确保所有栏目顶部对齐，修复歪斜基础 */
}

/* 各个区块样式（适配删除左侧栏目后的布局，缩短宽度） */
.footer-section {
  flex: 1;
  min-width: 180px;
  display: flex;
  flex-direction: column; /* 垂直布局，确保标题和列表对齐 */
  align-items: flex-start; /* 左对齐，修复文字歪斜 */
}

/* 联系我们区块单独优化（彻底修复歪斜问题） */
.contact-section {
  align-items: flex-start !important; /* 强制左对齐 */
  justify-content: flex-start;
}

/* 标题样式（修复歪斜，确保对齐） */
.footer-section h4 {
  font-size: 16px;
  margin-bottom: 12px;
  color: #8B4513 !important;
  transition: color 0.3s ease !important;
  text-align: left !important; /* 强制左对齐，避免歪斜 */
  line-height: 1.2; /* 固定行高，防止文字错位 */
  margin-top: 0; /* 清除默认上边距干扰 */
}

/* 夜间模式标题样式（强制生效） */
.footer.dark-mode .footer-section h4 {
  color: #D2B48C !important;
}

/* 列表样式 */
.footer-section ul {
  list-style: none;
  padding: 0 !important;
  margin: 0 !important; /* 清除默认边距干扰 */
  width: 100%; /* 占满父容器，确保对齐 */
}

.footer-section ul li {
  margin-bottom: 8px;
  color: #6B4F39 !important;
  transition: color 0.3s ease !important;
  font-size: 14px;
  line-height: 1.4; /* 固定行高，修复歪斜 */
  display: flex;
  align-items: center; /* 图标和文字垂直居中，避免歪斜 */
  width: 100%; /* 占满宽度，确保对齐一致 */
}

/* 夜间模式列表文字（强制生效） */
.footer.dark-mode .footer-section ul li {
  color: #C1A37F !important;
}

.footer-section ul li span {
  cursor: pointer;
  transition: color 0.3s ease;
  display: inline-block; /* 确保文字排版稳定 */
  flex: 1; /* 文字部分占满剩余空间，对齐更整齐 */
}

.footer-section ul li span:hover {
  color: #8B4513 !important;
}

/* 夜间模式 hover 颜色（强制生效） */
.footer.dark-mode .footer-section ul li span:hover {
  color: #F0E6D2 !important;
}

/* 联系信息样式（彻底修复歪斜问题） */
.contact-info {
  width: 100% !important;
}

.contact-info li {
  display: flex;
  align-items: center !important; /* 强制垂直居中 */
  justify-content: flex-start !important; /* 强制左对齐 */
  margin-bottom: 8px;
  font-size: 14px;
  line-height: 1.4;
}

.contact-info li i {
  margin-right: 8px !important;
  font-size: 14px;
  color: #8B4513 !important;
  transition: color 0.3s ease !important;
  flex-shrink: 0; /* 图标不收缩，确保位置固定 */
}

/* 夜间模式图标颜色（强制生效） */
.footer.dark-mode .contact-info li i {
  color: #D2B48C !important;
}

/* 社交媒体图标样式（缩小尺寸，缩短长度） */
.social-media {
  text-align: center;
  margin-bottom: 18px;
}

.social-icon {
  display: inline-block;
  width: 36px;
  height: 36px;
  line-height: 36px;
  text-align: center;
  background-color: #E8D4B9 !important;
  border-radius: 50%;
  margin: 0 8px;
  cursor: pointer;
  transition: all 0.3s ease !important;
}

/* 夜间模式社交图标背景（强制生效） */
.footer.dark-mode .social-icon {
  background-color: #3D3320 !important;
}

.social-icon:hover {
  background-color: #D2B48C !important;
  transform: translateY(-2px);
}

/* 夜间模式 hover 背景（强制生效） */
.footer.dark-mode .social-icon:hover {
  background-color: #4F432B !important;
}

.social-icon i {
  font-size: 18px;
  color: #8B4513 !important;
  transition: color 0.3s ease !important;
}

/* 夜间模式图标颜色（强制生效） */
.footer.dark-mode .social-icon i {
  color: #D2B48C !important;
}

/* 底部版权栏样式（优化间距，缩短长度） */
.bottom-bar {
  border-top: 1px solid #C1A37F !important;
  padding-top: 15px;
  text-align: center;
  transition: border-color 0.3s ease !important;
  width: 100%;
}

/* 夜间模式分割线（强制生效） */
.footer.dark-mode .bottom-bar {
  border-top-color: #3D3320 !important;
}

.copyright,
.extra-links {
  color: #6B4F39 !important;
  font-size: 12px;
  margin-bottom: 8px;
  transition: color 0.3s ease !important;
  text-align: center !important;
}

/* 夜间模式版权文字（强制生效） */
.footer.dark-mode .copyright,
.footer.dark-mode .extra-links {
  color: #C1A37F !important;
}

/* 分隔符样式 */
.divider {
  margin: 0 8px;
  color: #C1A37F !important;
  transition: color 0.3s ease !important;
}

/* 夜间模式分隔符（强制生效） */
.footer.dark-mode .divider {
  color: #3D3320 !important;
}

/* 链接悬停效果 */
.extra-links span:not(.divider) {
  cursor: pointer;
  transition: color 0.3s ease !important;
}

.extra-links span:not(.divider):hover {
  color: #8B4513 !important;
}

/* 夜间模式 hover 颜色（强制生效） */
.footer.dark-mode .extra-links span:not(.divider):hover {
  color: #F0E6D2 !important;
}
</style>