<template>
    <div class="cultural-page-wrapper">
        <div class="breadcrumb-nav">
            <span class="loc-icon">📍</span>
            <span class="loc-text">当前位置:</span>
            <el-breadcrumb separator-class="el-icon-arrow-right">
                <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
                <el-breadcrumb-item>非遗文化</el-breadcrumb-item>
            </el-breadcrumb>
        </div>

        <div class="modern-search-section">
            <div class="search-inner">
                <el-input 
                    v-model="searchKeyword" 
                    placeholder="探索非遗瑰宝..." 
                    class="custom-search-input"
                    @keyup.enter.native="handleSearch" 
                    clearable
                    @clear="handleSearch"
                >
                    <el-button slot="append" icon="el-icon-search" @click="handleSearch">搜索</el-button>
                </el-input>
                
                <div class="history-row" v-if="searchHistory.length">
                    <span class="history-title">最近搜索:</span>
                    <div class="tag-group">
                        <span 
                            v-for="(tag, index) in searchHistory" 
                            :key="index" 
                            class="history-chip"
                            @click="handleTagClick(tag)"
                        >
                            {{ tag }}
                            <i class="el-icon-close" @click.stop="handleTagClose(index)"></i>
                        </span>
                        <el-button type="text" size="mini" @click="clearHistory" class="clear-all-link">清空</el-button>
                    </div>
                </div>
            </div>
        </div>

        <div class="category-navigation">
            <div class="category-scroll">
                <div 
                    class="nav-pill" 
                    :class="{ active: currentType === null }" 
                    @click="handleTypeChange(null)"
                >全部</div>
                <div 
                    v-for="item in CulturalTypeDataList" 
                    :key="item.Id"
                    class="nav-pill" 
                    :class="{ active: currentType === item.Id }" 
                    @click="handleTypeChange(item.Id)"
                >
                    {{ item.Name }}
                </div>
            </div>
        </div>

        <PaginationBox ref="PaginationBox" :where="where" url="/Cultural/List">
            <template v-slot:content="{ data }">
                <div class="art-grid">
                    <div v-for="item in data" :key="item.Id" class="art-card" @click="ToDetail(item.Id)">
                        <div class="art-cover">
                            <img :src="item.ImageUrls" :alt="item.Name">
                            <div class="art-badge">{{ item.CulturalTypeDto.Name }}</div>
                        </div>
                        <div class="art-body">
                            <h3 class="art-title">{{ item.Name }}</h3>
                            <div class="art-meta">
                                <p><i class="el-icon-collection-tag"></i> 编号：{{ item.No }}</p>
                                <p><i class="el-icon-location-outline"></i> {{ item.PlaceDeclaration }}</p>
                            </div>
                            <div class="art-divider"></div>
                            <p class="art-desc">{{ item.Content }}</p>
                            <div class="art-footer">
                                <span class="batch-tag">第{{ item.BatchNo }}批</span>
                                <span class="more-link">查看详情 <i class="el-icon-right"></i></span>
                            </div>
                        </div>
                    </div>
                </div>
            </template>
        </PaginationBox>
    </div>
</template>

<script>
import PaginationBox from "@/components/Pagination/PaginationBox.vue";
import { mapGetters } from 'vuex';

export default {
    name: 'Cultural',
    computed: {
        ...mapGetters(['Token', 'UserInfo', 'RoleType', 'HasUserInfo', 'ColumnType', 'UserId'])
    },
    components: { PaginationBox },
    data() {
        return {
            where: {},
            CulturalTypeDataList: [],
            currentType: null,
            searchKeyword: '',
            searchHistory: JSON.parse(localStorage.getItem('culturalSearchHistory') || '[]'),
        }
    },
    created() {
        this.CulturalTypeListApi();
    },
    methods: {
        async CulturalTypeListApi() {
            let { Data: { Items } } = await this.$Post('/CulturalType/List', { Id: this.$route.query.CulturalTypeId });
            this.CulturalTypeDataList = Items;
            this.currentType = this.$route.query.CulturalTypeId || null;
            this.where = this.currentType ? { CulturalTypeId: this.currentType } : {};
        },
        handleTypeChange(typeId) {
            this.currentType = typeId;
            this.where = typeId ? { CulturalTypeId: typeId } : {};
            this.$refs.PaginationBox.Reload(this.where);
        },
        ToDetail(Id) {
            this.$router.push({
                path: '/Front/CulturalDetail',
                query: { CulturalId: Id }
            })
        },
        handleSearch() {
            this.where = { ...this.where, KeyWord: this.searchKeyword };
            this.$refs.PaginationBox.Reload(this.where);
            if (this.searchKeyword.trim()) {
                const history = new Set(this.searchHistory);
                history.add(this.searchKeyword);
                this.searchHistory = Array.from(history).slice(-10);
                localStorage.setItem('culturalSearchHistory', JSON.stringify(this.searchHistory));
            }
        },
        handleTagClick(tag) {
            this.searchKeyword = tag;
            this.handleSearch();
        },
        handleTagClose(index) {
            this.searchHistory.splice(index, 1);
            localStorage.setItem('culturalSearchHistory', JSON.stringify(this.searchHistory));
        },
        clearHistory() {
            this.searchHistory = [];
            localStorage.setItem('culturalSearchHistory', JSON.stringify(this.searchHistory));
        },
    },
}
</script>

<style scoped>
/* 整体背景与容器 */
.cultural-page-wrapper {
    padding: 20px 40px; /* 增加左右内边距 */
    background-color: #fcfcfc;
    min-height: 100vh;
    max-width: 1400px; /* 限制最大宽度，防止大屏下卡片太稀疏 */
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
.loc-text { font-weight: 600; color: #333; margin-right: 15px; font-size: 14px; }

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
.custom-search-input /deep/ .el-input__inner {
    border-radius: 25px 0 0 25px;
    height: 50px;
    border: 2px solid #e0e0e0;
    padding-left: 25px;
}
.custom-search-input /deep/ .el-input-group__append {
    border-radius: 0 25px 25px 0;
    background-color: #333;
    color: white;
    border: 2px solid #333;
    padding: 0 25px;
}

/* 历史记录 */
.history-row {
    margin-top: 12px;
    display: flex;
    align-items: center;
}
.history-title { font-size: 12px; color: #999; margin-right: 10px; }
.history-chip {
    display: inline-flex;
    align-items: center;
    padding: 4px 12px;
    background: #eee;
    border-radius: 15px;
    font-size: 12px;
    color: #666;
    margin-right: 8px;
    cursor: pointer;
    transition: 0.2s;
}
.history-chip:hover { background: #e0e0e0; }

/* 胶囊导航 */
.category-navigation {
    margin: 30px 0;
    overflow-x: auto;
}
.category-scroll {
    display: flex;
    gap: 12px;
    padding-bottom: 10px;
}
.nav-pill {
    white-space: nowrap;
    padding: 8px 24px;
    border-radius: 20px;
    border: 1px solid #ddd;
    color: #555;
    cursor: pointer;
    transition: all 0.3s ease;
}
.nav-pill.active {
    background: #333;
    border-color: #333;
    color: #fff;
}

/* --- 核心修改部分：艺术网格卡片 --- */
.art-grid {
    display: grid;
    /* 修改 1：降低最小宽度(260px)，让卡片在普通分辨率下能排下更多列 */
    /* 修改 2：间距稍微缩小(20px)，提高空间利用率 */
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 20px;
    padding: 10px 0;
}

/* 修改 3：针对超大屏幕，强制每行最多显示 4 个（可选） */
@media (min-width: 1200px) {
    .art-grid {
        grid-template-columns: repeat(4, 1fr);
        gap: 25px;
    }
}

/* 修改 4：针对中等屏幕，显示 3 个 */
@media (max-width: 1199px) and (min-width: 850px) {
    .art-grid {
        grid-template-columns: repeat(3, 1fr);
    }
}

/* 修改 5：针对平板屏幕，显示 2 个 */
@media (max-width: 849px) and (min-width: 500px) {
    .art-grid {
        grid-template-columns: repeat(2, 1fr);
    }
}

/* 修改 6：针对手机屏幕，显示 1 个 */
@media (max-width: 499px) {
    .art-grid {
        grid-template-columns: 1fr;
    }
}

.art-card {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    transition: all 0.4s;
    border: 1px solid #f0f0f0;
    display: flex;
    flex-direction: column; /* 纵向排列 */
    height: 100%; /* 高度一致 */
}
.art-card:hover {
    transform: translateY(-8px);
    box-shadow: 0 15px 30px rgba(0,0,0,0.1);
}
.art-cover {
    position: relative;
    height: 180px; /* 略微减小高度，适配窄卡片 */
}
.art-cover img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
.art-badge {
    position: absolute;
    top: 10px;
    right: 10px;
    background: rgba(255,255,255,0.9);
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 11px;
    color: #333;
}
.art-body { 
    padding: 15px; 
    flex: 1; /* 自动撑满剩余高度 */
    display: flex;
    flex-direction: column;
}
.art-title {
    font-size: 17px;
    margin: 0 0 10px 0;
    color: #2c3e50;
    white-space: nowrap; /* 标题不换行 */
    overflow: hidden;
    text-overflow: ellipsis;
}
.art-meta {
    font-size: 12px;
    color: #7f8c8d;
    line-height: 1.6;
}
.art-divider {
    height: 1px;
    background: #f0f0f0;
    margin: 12px 0;
}
.art-desc {
    font-size: 13px;
    color: #666;
    height: 40px;
    line-height: 1.5;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    margin-bottom: 15px;
}
.art-footer {
    margin-top: auto; /* 推到最底部 */
    display: flex;
    justify-content: space-between;
    align-items: center;
}
.batch-tag {
    background: #fdf2f2;
    color: #e74c3c;
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 11px;
}
.more-link {
    font-size: 12px;
    color: #3498db;
}
</style>