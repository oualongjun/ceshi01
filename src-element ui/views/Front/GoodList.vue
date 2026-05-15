<template>
  <div class="cultural-page-wrapper">
    <!-- 面包屑导航 -->
    <div class="breadcrumb-nav">
      <span class="loc-icon">📍</span>
      <span class="loc-text">当前位置:</span>
      <el-breadcrumb separator-class="el-icon-arrow-right">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 搜索区域 -->
    <div class="modern-search-section">
      <div class="search-inner">
        <GoodSearch @Search="SearchCallBack"></GoodSearch>
      </div>
    </div>

    <!-- 市场卡片 -->
    <div class="market-card-wrapper">
      <MarketCard></MarketCard>
    </div>

    <!-- 官方推荐 -->
    <div class="section-block">
      <div class="section-title">官方推荐</div>
      <Pagination url="/Good/List" ref="Pagination" :where="{}" :limit="8">
        <template v-slot:content="{ data }">
          <div class="art-grid">
            <div 
              v-for="item in data" 
              :key="item.Id" 
              class="grid-card-item"
            >
              <GoodListCard :DataList="[item]"></GoodListCard>
            </div>
          </div>
        </template>
      </Pagination>
    </div>

    <!-- 猜你喜欢 -->
    <div class="section-block">
      <div class="section-title">猜你喜欢</div>
    </div>
  </div>
</template>

<script>
import GoodSearch from "./GoodSearch.vue";
import MarketCard from "./MarketCard.vue";
import Pagination from "@/components/Pagination/PaginationBox.vue";
import GoodListCard from "./GoodListCard.vue";

export default {
  name: "Home",
  components: {
    MarketCard,
    GoodSearch,
    Pagination,
    GoodListCard
  },
  data() {
    return {};
  },
  methods: {
    SearchCallBack(e) {
      this.$router.push({
        path: "/Front/GoodSearchResult",
        query: {
          KeyWord: e
        }
      });
    }
  }
};
</script>

<style scoped>
/* 整体布局 完全对齐非遗页面 */
.cultural-page-wrapper {
  padding: 20px 40px;
  background-color: #fcfcfc;
  min-height: 100vh;
  max-width: 1400px;
  margin: 0 auto;
}

/* 面包屑 */
.breadcrumb-nav {
  display: flex;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}
.loc-icon { margin-right: 8px; }
.loc-text {
  font-weight: 600;
  color: #333;
  margin-right: 15px;
  font-size: 14px;
}

/* 搜索区域 */
.modern-search-section {
  margin: 30px 0;
  display: flex;
  justify-content: center;
}
.search-inner {
  width: 100%;
  max-width: 700px;
}

/* 模块样式 */
.section-block {
  margin-bottom: 40px;
}
.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 20px;
  padding-left: 5px;
  border-left: 4px solid #333;
}
.market-card-wrapper {
  margin: 30px 0;
}

/* 核心：商品网格布局 */
.art-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
  padding: 10px 0;
}

.grid-card-item {
  height: 100%;
}

/* 响应式 */
@media (min-width: 1200px) {
  .art-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 25px;
  }
}
@media (max-width: 1199px) and (min-width: 850px) {
  .art-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
@media (max-width: 849px) and (min-width: 500px) {
  .art-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 499px) {
  .art-grid {
    grid-template-columns: 1fr;
  }
}
</style>