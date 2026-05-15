<template>
  <div class="page-container profile-enhanced">
    <div class="header-section">
      <el-page-header @back="goBack()" content="个人中心" class="custom-header">
      </el-page-header>
    </div>

    <div class="user-hero-card card">
      <div class="user-info-flex">
        <div class="avatar-container">
          <img :src="UserInfo.ImageUrls ? UserInfo.ImageUrls : require('@/assets/普通用户头像.png')" class="avatar-img">
          <div class="status-badge"></div>
        </div>
        <div class="info-content">
          <h2 class="user-name">{{ UserInfo.Name || '未设置昵称' }}</h2>
          <div class="account-details">
            <span class="account-label">账号体系：</span>
            <span class="account-id">{{ UserInfo.UserName }}</span>
          </div>
        </div>
        <div class="action-btn">
          <el-button type="primary" plain round size="small" @click="ToUrl('/Front/UserPerson')">编辑资料</el-button>
        </div>
      </div>
    </div>

    <div class="menu-matrix card">
      <div class="menu-header">
        <span class="title">我的服务</span>
        <span class="subtitle">管理您的订单、收藏及个人偏好</span>
      </div>
      
      <div class="menu-grid">
        <div class="menu-item" @click="ToUrl('/Front/UserPerson')">
          <div class="icon-wrapper bg-soft-red">
            <img class="menu-icon" :src="require('@/assets/gerenxinxi.png')">
          </div>
          <span class="menu-tit">个人信息</span>
        </div>

        <div class="menu-item" @click="ToUrl('/Front/BuyCard')">
          <div class="icon-wrapper bg-soft-orange">
            <img class="menu-icon" :src="require('@/assets/gouwuche-copy.png')">
          </div>
          <span class="menu-tit">购物车</span>
        </div>

        <div class="menu-item" @click="ToUrl('/Front/MyOrderList')">
          <div class="icon-wrapper bg-soft-blue">
            <img class="menu-icon" :src="require('@/assets/wodedingdan.png')">
          </div>
          <span class="menu-tit">我的订单</span>
        </div>

        <div class="menu-item" @click="ToUrl('/Front/MyUserAddress')">
          <div class="icon-wrapper bg-soft-brown">
            <img class="menu-icon" :src="require('@/assets/shouhuodizhi.png')">
          </div>
          <span class="menu-tit">收货地址</span>
        </div>

        <div class="menu-item" @click="ToUrl('/Front/GoodCollect')">
          <div class="icon-wrapper bg-soft-red-light">
            <img class="menu-icon" :src="require('@/assets/shoucang-yishoucang.png')">
          </div>
          <span class="menu-tit">非遗周边</span>
        </div>

        <div class="menu-item" @click="ToUrl('/Front/TopicMy')">
          <div class="icon-wrapper bg-soft-orange">
            <img class="menu-icon" :src="require('@/assets/wodewenzhang.png')">
          </div>
          <span class="menu-tit">我的文章</span>
        </div>

        <div class="menu-item" @click="ToUrl('/Front/MyTopicCollect')">
          <div class="icon-wrapper bg-soft-yellow">
            <img class="menu-icon" :src="require('@/assets/shoucang-yishoucang_1.png')">
          </div>
          <span class="menu-tit">文章收藏</span>
        </div>

        <div class="menu-item" @click="ToUrl('/Front/PasswordEdit')">
          <div class="icon-wrapper bg-soft-blue-light">
            <img class="menu-icon" :src="require('@/assets/xiugaimima.png')">
          </div>
          <span class="menu-tit">修改密码</span>
        </div>

        <div class="menu-item logout-item" @click="LogOut()">
          <div class="icon-wrapper bg-soft-gold">
            <img class="menu-icon" :src="require('@/assets/tuichu.png')">
          </div>
          <span class="menu-tit">安全退出</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  name: "UserCenter",
  computed: {
    ...mapGetters(['UserInfo'])
  },
  methods: {
    goBack() {
      this.$router.go(-1);
    },
    ToUrl(url) {
      this.$router.push({ path: url });
    },
    async LogOut() {
      this.$confirm('确定要退出登录吗?', '提示', {
        type: 'warning'
      }).then(async () => {
        await this.$store.dispatch('Logout');
        this.$router.push(`/`);
      }).catch(() => {});
    },
  },
};
</script>

<style scoped>
.profile-enhanced {
  background-color: #f8faff;
  min-height: 100vh;
  padding: 20px;
}

.card {
  background: #ffffff;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(153, 163, 174, 0.08);
  margin-bottom: 20px;
  padding: 25px;
  border: 1px solid #f0f2f5;
}

.header-section {
  padding: 10px 5px 20px;
}

.user-hero-card {
  background: linear-gradient(135deg, #ffffff 0%, #f6f9ff 100%);
  position: relative;
  overflow: hidden;
}

.user-info-flex {
  display: flex;
  align-items: center;
}

.avatar-container {
  position: relative;
  padding: 5px;
  background: #fff;
  border-radius: 50%;
  box-shadow: 0 4px 15px rgba(0,0,0,0.08);
}

.avatar-img {
  width: 85px;
  height: 85px;
  border-radius: 50%;
  display: block;
}

.status-badge {
  position: absolute;
  bottom: 8px;
  right: 8px;
  width: 14px;
  height: 14px;
  background: #52c41a;
  border: 2px solid #fff;
  border-radius: 50%;
}

.info-content {
  margin-left: 25px;
  flex: 1;
}

.user-name {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.account-details {
  font-size: 14px;
  color: #8c8c8c;
}

.account-id {
  color: #409eff;
  font-weight: 500;
}

.menu-header {
  margin-bottom: 30px;
  display: flex;
  flex-direction: column;
}

.menu-header .title {
  font-size: 18px;
  font-weight: 700;
  color: #333;
}

.menu-header .subtitle {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}

.menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 25px 15px;
  border-radius: 16px;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  cursor: pointer;
  background: #fff;
}

.menu-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.05);
}

.icon-wrapper {
  width: 65px;
  height: 65px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15px;
}

.menu-icon {
  width: 32px;
  height: 32px;
  object-fit: contain;
}

.menu-tit {
  font-size: 15px;
  font-weight: 500;
  color: #4a4a4a;
}

/* 颜色系统微调，匹配新图标颜色 */
.bg-soft-blue        { background: #eef5ff; } /* 对应 wodedingdan */
.bg-soft-blue-light  { background: #f0f7ff; } /* 对应 xiugaimima */
.bg-soft-orange      { background: #fff7e6; } /* 对应 gouwuche / wodewenzhang */
.bg-soft-red         { background: #fff1f0; } /* 对应 gerenxinxi */
.bg-soft-red-light   { background: #fff5f5; } /* 对应 shoucang 星号 */
.bg-soft-yellow      { background: #feffe6; } /* 对应 shoucang_1 星号 */
.bg-soft-brown       { background: #f5eceb; } /* 对应 shouhuodizhi */
.bg-soft-gold        { background: #fffbe6; } /* 对应 tuichu */

.logout-item .menu-tit {
  color: #d48806; /* 匹配退出图标的金黄色 */
}

@media (max-width: 600px) {
  .menu-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
  }
  .menu-item {
    padding: 15px 5px;
  }
  .icon-wrapper {
    width: 50px;
    height: 50px;
  }
  .menu-tit {
    font-size: 12px;
  }
}
</style>