<template>
  <div class="home-wrapper">
    <div class="breadcrumb-container">
      <i class="el-icon-location-outline"></i>
      <span class="loc-text">当前位置:</span>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>精选推荐</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="hero-section">
      <div class="notice-card">
        <div class="card-header">
          <div class="header-left">
            <span class="header-icon"></span>
            <h3>系统公告</h3>
          </div>
          <el-button type="primary" size="mini" round plain @click="viewMore">更多</el-button>
        </div>
        <div class="notice-scroll-list">
          <div v-for="item in SysNoticeDataList" :key="item.Id" class="notice-row" @click="ToNoticeDetail(item)">
            <div class="notice-dot"></div>
            <div class="notice-main">
              <div class="notice-title">{{ item.Title }}</div>
              <div class="notice-time">{{ item.CreationTime }}</div>
            </div>
          </div>
          <el-empty v-if="SysNoticeDataList.length === 0" description="暂无公告" :image-size="60"></el-empty>
        </div>
      </div>

      <div class="carousel-wrapper">
        <el-carousel :interval="6000" height="400px" indicator-position="outside">
          <el-carousel-item v-for="(img, idx) in bannerList" :key="idx">
            <div class="banner-box">
              <img class="banner-img" :src="img.src" />
              <div class="banner-mask"></div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

    <div class="recommend-section">
      <div class="section-title">
        <div class="title-wrap">
          <h2>精选文章</h2>
          <div class="title-line"></div>
        </div>
        <div class="more-link" @click="viewMoreTopics">探索更多文章 <i class="el-icon-right"></i></div>
      </div>

      <PaginationBox ref="TopicPaginationBox" :where="{}" url="/Topic/RecommendTop10" :limit="6">
        <template v-slot:content="{ data }">
          <div class="topic-grid">
            <div v-for="(item, index) in data" :key="index" class="topic-card" @click="toTopicDetail(item)">
              <div class="topic-cover">
                <img :src="item.Cover" alt="cover">
                <div class="topic-tag">
                  {{ item.TopicTypeDto ? item.TopicTypeDto.Name : '未分类' }}
                </div>
              </div>
              <div class="topic-body">
                <h4 class="topic-title">{{ item.Title }}</h4>
                <div class="topic-footer">
                  <div class="user-info">
                    <el-avatar :size="20" icon="el-icon-user"></el-avatar>
                    <span>{{ item.CreatorAppUserDto ? item.CreatorAppUserDto.Name : '匿名' }}</span>
                  </div>
                  <span class="post-date">{{ item.CreationTime }}</span>
                </div>
              </div>
            </div>
          </div>
        </template>
      </PaginationBox>
    </div>
  </div>
</template>

<script>
import PaginationBox from "@/components/Pagination/PaginationBox.vue";
import { mapGetters } from 'vuex';

export default {
  name: 'Home',
  components: { PaginationBox },
  computed: {
    ...mapGetters(['Token', 'UserInfo', 'RoleType', 'HasUserInfo', 'ColumnType', "UserId"]),
    bannerList() {
      return [
        { src: require('@/assets/banner01.jpg') },
        { src: require('@/assets/banner02.jpg') },
        { src: require('@/assets/banner03.jpg') },
        { src: require('@/assets/banner04.jpg') }
      ]
    }
  },
  data() {
    return {
      SysNoticeDataList: [],
    }
  },
  created() {
    this.SysNoticeListApi();
  },
  methods: {
    async SysNoticeListApi() {
      let { Data: { Items } } = await this.$Post('/SysNotice/List', { Id: this.$route.query.SysNoticeId });
      this.SysNoticeDataList = Items;
    },
    viewMore() {
      this.$router.push('/Front/SysNoticeList');
    },
    async ToNoticeDetail(item) {
      this.$router.push({
        path: '/Front/SysNoticeDetail',
        query: { SysNoticeId: item.Id }
      })
    },
    viewMoreTopics() {
      this.$router.push('/Front/TopicList');
    },
    toTopicDetail(item) {
      this.$router.push({
        path: '/Front/TopicDetail',
        query: { TopicId: item.Id }
      });
    }
  }
}
</script>

<style scoped>
/* 全局容器 */
.home-wrapper {
  background-color: #f8fafc;
  padding: 20px;
  min-height: 100vh;
  font-family: "Helvetica Neue", Helvetica, "PingFang SC", sans-serif;
}

/* 面包屑 */
.breadcrumb-container {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.03);
}
.loc-text {
  font-size: 13px;
  color: #64748b;
  margin: 0 10px;
  font-weight: 600;
}

/* 顶部区域布局优化 */
.hero-section {
  display: flex;
  gap: 25px;
  margin-bottom: 30px;
  align-items: flex-start; /* 顶部对齐 */
}

/* 公告栏卡片：固定高度适配轮播图 */
.notice-card {
  flex: 1; /* 比例通常为 1:2 或 1:3 */
  height: 400px; /* 强制与轮播图高度一致 */
  background: #ffffff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.carousel-wrapper {
  flex: 3; /* 右侧轮播图占据更多空间 */
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0,0,0,0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 2px solid #f1f5f9;
  margin-bottom: 15px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}
.header-icon {
  width: 4px;
  height: 18px;
  background: #4f46e5;
  border-radius: 2px;
}
.card-header h3 {
  margin: 0;
  font-size: 17px;
  color: #1e293b;
}

/* 内部列表滚动控制 */
.notice-scroll-list {
  flex: 1;
  overflow-y: auto;
  padding-right: 5px;
}
/* 滚动条美化 */
.notice-scroll-list::-webkit-scrollbar { width: 4px; }
.notice-scroll-list::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }

.notice-row {
  display: flex;
  align-items: flex-start;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.notice-row:hover {
  background: #f1f5f9;
  transform: translateX(5px);
}
.notice-dot {
  width: 6px;
  height: 6px;
  background: #6366f1;
  border-radius: 50%;
  margin-top: 6px;
  margin-right: 12px;
}
.notice-main { flex: 1; }
.notice-title {
  font-size: 14px;
  color: #334155;
  font-weight: 500;
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.notice-time {
  font-size: 11px;
  color: #94a3b8;
}

.banner-box {
  position: relative;
  height: 100%;
}
.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.banner-mask {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40%;
  background: linear-gradient(to top, rgba(0,0,0,0.4), transparent);
}

/* 推荐文章区域 */
.recommend-section {
  margin-top: 40px;
}
.section-title {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 25px;
}
.title-wrap h2 {
  margin: 0;
  font-size: 24px;
  color: #0f172a;
}
.title-line {
  width: 40px;
  height: 4px;
  background: #4f46e5;
  margin-top: 8px;
  border-radius: 2px;
}
.more-link {
  color: #6366f1;
  font-size: 14px;
  cursor: pointer;
  font-weight: 600;
  transition: opacity 0.2s;
}
.more-link:hover { opacity: 0.8; }

.topic-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 25px;
}

.topic-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  cursor: pointer;
  border: 1px solid #f1f5f9;
}
.topic-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 30px rgba(0,0,0,0.1);
}
.topic-cover {
  height: 200px;
  position: relative;
  overflow: hidden;
}
.topic-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.topic-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(255, 255, 255, 0.9);
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  color: #4f46e5;
  font-weight: 600;
  backdrop-filter: blur(4px);
}
.topic-body { padding: 18px; }
.topic-title {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #1e293b;
  line-height: 1.5;
  height: 48px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.topic-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #f1f5f9;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
}
.post-date { font-size: 12px; color: #94a3b8; }

/* 适配移动端 */
@media (max-width: 1024px) {
  .hero-section { flex-direction: column-reverse; } /* 移动端让轮播图回顶部 */
  .notice-card { height: auto; max-height: 400px; }
  .topic-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>