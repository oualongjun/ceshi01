<template>
    <div class="page-container shopping-cart-v2">
        <div class="breadcrumb-wrapper">
            <el-breadcrumb separator-class="el-icon-arrow-right">
                <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
                <el-breadcrumb-item :to="{ path: '/Front/PersonCenter' }">个人中心</el-breadcrumb-item>
                <el-breadcrumb-item class="current-page">我的购物车</el-breadcrumb-item>
            </el-breadcrumb>
        </div>

        <div class="cart-header-card card">
            <el-page-header @back="goBack()" title="返回" content="我的购物车 (探索非遗之美)">
            </el-page-header>
        </div>

        <div class="main-layout margin-top-sm">
            <div class="cart-list-section">
                <div class="cart-card card">
                    <div class="cart-title-row">
                        <h4 class="section-title">全部非遗周边 <span class="count-tag">{{ TotalCount }}</span></h4>
                        <div class="op-group" v-if="DataList.length > 0">
                            <el-checkbox v-model="AllCheck" @change="AllCheckChange">全选</el-checkbox>
                            <el-divider direction="vertical"></el-divider>
                            <el-button type="text" class="btn-batch-del" icon="el-icon-delete" @click="BatchDeleteBuycard">批量删除</el-button>
                        </div>
                    </div>

                    <el-empty description="您的购物车空空如也，快去挑选非遗好物吧" v-if="DataList.length == 0">
                        <el-button type="primary" round @click="$router.push('/')">去逛逛</el-button>
                    </el-empty>

                    <template v-else>
                        <div class="shop-group" v-for="(item, index) in DataList" :key="item.ShopDto.Id" v-if="item.BuyCardDtos.length > 0">
                            <div class="shop-header">
                                <div class="shop-info">
                                    <img :src="item.ShopDto.LogoCover" class="shop-logo">
                                    <span class="shop-name">{{ item.ShopDto.Name }}</span>
                                    <i class="el-icon-arrow-right"></i>
                                </div>
                            </div>

                            <div class="goods-list">
                                <div class="goods-item" v-for="(Buycard, BuycardIndex) in item.BuyCardDtos" :key="Buycard.Id">
                                    <div class="item-check">
                                        <el-checkbox v-model="Buycard.Checked" @change="CheckChange"></el-checkbox>
                                    </div>
                                    <div class="item-pic">
                                        <el-image :src="Buycard.GoodDto.Cover" fit="cover" lazy></el-image>
                                    </div>
                                    <div class="item-detail">
                                        <div class="item-name">{{ Buycard.GoodDto.Name }}</div>
                                        <div class="item-spec">默认规格</div>
                                        <div class="item-price-row">
                                            <span class="unit-price">￥{{ Buycard.GoodDto.Price }}</span>
                                            <div class="qty-control">
                                                <el-input-number @change="QtyChange(Buycard)" v-model="Buycard.Qty" :min="1" :max="Buycard.GoodDto.Stock" size="mini" controls-position="right"></el-input-number>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="item-action">
                                        <el-button type="text" class="del-text" @click="DeleteBuycard(Buycard, BuycardIndex)">移除</el-button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </template>
                </div>
            </div>

            <div class="summary-section">
                <div :class="['summary-sticky-card', ScroolTop > 100 ? 'is-fixed' : '']">
                    <div class="summary-inner card">
                        <h3 class="summary-title">结算账单</h3>
                        
                        <div class="summary-stats">
                            <div class="stat-item">
                                <span>商品数量</span>
                                <span>{{ CheckBuyCardDtos.length }} 件</span>
                            </div>
                            <div class="stat-item">
                                <span>运费</span>
                                <span class="free-shipping">包邮</span>
                            </div>
                        </div>

                        <el-divider></el-divider>

                        <div class="selected-preview" v-if="CheckBuyCardDtos.length > 0">
                            <p class="preview-label">待结算商品清单：</p>
                            <div class="preview-scroll-box">
                                <div class="preview-item" v-for="(item, index) in CheckBuyCardDtos" :key="index">
                                    <img :src="item.GoodDto.Cover">
                                </div>
                            </div>
                        </div>

                        <div class="summary-footer">
                            <div class="total-price-box">
                                <span class="total-label">应付合计</span>
                                <span class="total-amount"><small>￥</small>{{ TotalMoney }}</span>
                            </div>
                            <button class="checkout-btn" :disabled="CheckBuyCardDtos.length === 0" @click="ToOrder()">
                                立即结算
                                <i class="el-icon-right"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import { mapGetters } from "vuex";
export default {
    name: "buycardd",
    computed: {
        ...mapGetters(["UserId", "UserInfo"]),
        TotalCount() {
            return this.DataList.reduce((acc, shop) => acc + shop.BuyCardDtos.length, 0);
        }
    },
    data() {
        return {
            DataList: [],
            AllCheck: false,
            CheckBuyCardDtos: [],
            TotalMoney: 0,
            ScroolTop: 0,
        };
    },
    async created() {
        await this.GetShopSummaryListApi();
        await this.SummaryCaculate();
    },
    mounted() {
        window.addEventListener("scroll", this.ScrollCallBack)
    },
    destroyed() {
        window.removeEventListener("scroll", this.ScrollCallBack)
    },
    methods: {
        goBack() {
            this.$router.go(-1);
        },
        async GetShopSummaryListApi() {
            let { Data } = await this.$Post("/BuyCard/ShopSummaryList", { BelongUserId: this.UserId });
            Data.forEach((item) => {
                item.BuyCardDtos.forEach((buycard) => {
                    buycard.Checked = false;
                })
            })
            this.DataList = Data;
        },
        async DeleteBuycard(item, index) {
            let { Success } = await this.$PostDelete("/BuyCard/Delete", { Id: item.Id })
            if (Success) {
                let shop = this.DataList.find(x => x.ShopDto.Id == item.ShopId);
                if(shop) {
                    shop.BuyCardDtos.splice(index, 1);
                }
            }
            this.SummaryCaculate();
        },
        async QtyChange(item) {
            let { Success } = await this.$Post("/BuyCard/CreateOrEdit", item);
            if (Success) {
                this.$message.success('数量已更新');
            }
            this.SummaryCaculate();
        },
        AllCheckChange() {
            this.DataList.forEach((item) => {
                item.BuyCardDtos.forEach((buycard) => {
                    buycard.Checked = this.AllCheck;
                })
            })
            this.SummaryCaculate();
        },
        CheckChange() {
            this.SummaryCaculate();
        },
        async BatchDeleteBuycard() {
            let buyCardIds = this.DataList.map(x => x.BuyCardDtos).flat().filter(x => x.Checked == true).map(x => x.Id);
            if (buyCardIds.length == 0) {
                this.$message.warning("请先勾选需要删除的商品");
                return;
            }
            await this.$confirm('确定要从购物车移除选中的商品吗？', '提示', { type: 'warning' });
            let { Success } = await this.$PostDelete("/BuyCard/BatchDelete", { Ids: buyCardIds })
            this.GetShopSummaryListApi();
            this.SummaryCaculate();
        },
        async SummaryCaculate() {
            let buyCardDtos = this.DataList.map(x => x.BuyCardDtos).flat().filter(x => x.Checked == true);
            this.CheckBuyCardDtos = buyCardDtos;
            let totalMoney = 0;
            this.CheckBuyCardDtos.forEach(x => totalMoney += x.GoodDto.Price * x.Qty)
            this.TotalMoney = parseFloat(totalMoney).toFixed(2);
        },
        async ScrollCallBack() {
            this.ScroolTop = window.scrollY;
        },
        async ToOrder() {
            let orderList = [];
            let selectedGoods = this.DataList.map(x => x.BuyCardDtos).flat().filter(x => x.Checked == true);
            
            if (selectedGoods.length == 0) {
                this.$message.warning('请选择需要结算的商品');
                return;
            }

            let shopIds = Array.from(new Set(selectedGoods.map(x => x.ShopId)));
            for (var shopId of shopIds) {
                let data = this.DataList.find(x => x.ShopDto.Id == shopId);
                let orderDet = data.BuyCardDtos.filter(x => x.Checked == true).map(x => ({
                    GoodDto: x.GoodDto,
                    Qty: x.Qty,
                    GoodId: x.GoodId,
                    BuyCardId: x.Id,
                }));
                orderList.push({
                    OrderDet: orderDet,
                    ShopDto: data.ShopDto
                });
            }

            let tick = new Date().getTime();
            localStorage.setItem(tick, JSON.stringify(orderList));
            this.$router.push({
                path: "/Front/ToOrder",
                query: { tick: tick }
            })
        }
    }
}
</script>

<style scoped>
.shopping-cart-v2 {
    background-color: #f8fafc;
    min-height: 100vh;
    padding-bottom: 50px;
}

.breadcrumb-wrapper {
    padding: 15px 0;
}

.current-page {
    font-weight: 600;
    color: #1a1a1a;
}

.cart-header-card {
    background: #fff;
    padding: 20px;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.main-layout {
    display: flex;
    gap: 20px;
}

/* 左侧列表样式 */
.cart-list-section {
    flex: 1;
}

.cart-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 4px 20px rgba(0,0,0,0.05);
}

.cart-title-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
}

.section-title {
    margin: 0;
    font-size: 20px;
    font-weight: 700;
    color: #2d3436;
}

.count-tag {
    font-size: 14px;
    background: #f1f2f6;
    padding: 2px 10px;
    border-radius: 20px;
    margin-left: 8px;
    color: #636e72;
}

.btn-batch-del {
    color: #ff4757;
}

/* 店铺样式 */
.shop-group {
    margin-bottom: 30px;
    border: 1px solid #f1f2f6;
    border-radius: 12px;
    overflow: hidden;
}

.shop-header {
    background: #fdfdfe;
    padding: 12px 20px;
    border-bottom: 1px solid #f1f2f6;
}

.shop-info {
    display: flex;
    align-items: center;
    gap: 10px;
    font-weight: 600;
    cursor: pointer;
}

.shop-logo {
    width: 28px;
    height: 28px;
    border-radius: 6px;
}

/* 商品项样式 */
.goods-item {
    display: flex;
    align-items: center;
    padding: 20px;
    transition: all 0.3s;
    border-bottom: 1px solid #f8f9fa;
}

.goods-item:last-child {
    border-bottom: none;
}

.goods-item:hover {
    background-color: #fafafa;
}

.item-pic {
    width: 100px;
    height: 100px;
    margin: 0 20px;
}

.item-pic .el-image {
    width: 100%;
    height: 100%;
    border-radius: 12px;
}

.item-detail {
    flex: 1;
}

.item-name {
    font-size: 16px;
    font-weight: 600;
    color: #2d3436;
    margin-bottom: 8px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.item-spec {
    font-size: 12px;
    color: #b2bec3;
    margin-bottom: 15px;
}

.item-price-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.unit-price {
    color: #ff4757;
    font-size: 18px;
    font-weight: 700;
}

.item-action {
    padding-left: 30px;
}

.del-text {
    color: #a4b0be;
}

.del-text:hover {
    color: #ff4757;
}

/* 右侧结算面板样式 */
.summary-section {
    width: 360px;
}

.summary-sticky-card {
    transition: all 0.3s ease;
}

.summary-sticky-card.is-fixed {
    position: fixed;
    top: 20px;
    width: 360px;
    z-index: 100;
}

.summary-inner {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 10px 30px rgba(0,0,0,0.08);
    border: 1px solid rgba(255, 71, 87, 0.1);
}

.summary-title {
    margin: 0 0 20px 0;
    font-size: 18px;
    font-weight: 700;
}

.stat-item {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    color: #636e72;
    font-size: 14px;
}

.free-shipping {
    color: #2ed573;
    font-weight: 600;
}

.selected-preview {
    margin-top: 15px;
}

.preview-label {
    font-size: 13px;
    color: #2d3436;
    margin-bottom: 10px;
}

.preview-scroll-box {
    display: flex;
    gap: 8px;
    overflow-x: auto;
    padding-bottom: 10px;
}

.preview-item img {
    width: 50px;
    height: 50px;
    border-radius: 8px;
    object-fit: cover;
    border: 1px solid #f1f2f6;
}

.total-price-box {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin: 20px 0;
}

.total-label {
    font-weight: 600;
    color: #2d3436;
}

.total-amount {
    color: #ff4757;
    font-size: 28px;
    font-weight: 800;
}

.total-amount small {
    font-size: 16px;
    margin-right: 2px;
}

.checkout-btn {
    width: 100%;
    height: 54px;
    background: linear-gradient(135deg, #ff6b81, #ff4757);
    color: white;
    border: none;
    border-radius: 12px;
    font-size: 18px;
    font-weight: 700;
    cursor: pointer;
    transition: all 0.3s;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    box-shadow: 0 6px 20px rgba(255, 71, 87, 0.3);
}

.checkout-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(255, 71, 87, 0.4);
}

.checkout-btn:disabled {
    background: #dfe6e9;
    box-shadow: none;
    cursor: not-allowed;
}
</style>