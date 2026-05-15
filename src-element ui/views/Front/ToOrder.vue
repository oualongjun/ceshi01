<template>
  <div class="order-page-wrapper">
    <div class="breadcrumb-container">
      <span class="loc-label">您当前的位置:</span>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>订单确认</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="main-content shadow-card">
      <div class="page-header-box">
        <el-page-header @back="goBack()" content="确认订单详情"></el-page-header>
      </div>

      <div class="steps-wrapper">
        <el-steps :active="active" finish-status="success" align-center>
          <el-step title="地址选择"></el-step>
          <el-step title="核对信息"></el-step>
          <el-step title="支付订单"></el-step>
          <el-step title="等待收货"></el-step>
          <el-step title="完成评价"></el-step>
        </el-steps>
      </div>

      <section class="section-box">
        <div class="section-title">
          <span><i class="el-icon-location-outline"></i> 选择收货地址</span>
          <el-button type="text" icon="el-icon-edit" @click="ToEditAddress()">管理地址</el-button>
        </div>
        <div class="address-grid">
          <div 
            v-for="(item, index) in UserAddressList" 
            :key="index"
            class="address-card"
            :class="{ 'is-active': AddressCheckedId == item.Id }"
            @click="SelectAddress(item)"
          >
            <div class="card-header">
              <span class="user-name">{{ item.Name }}</span>
              <span class="user-tag" v-if="index === 0">默认</span>
            </div>
            <div class="card-body">
              <p class="phone">{{ item.Phone }}</p>
              <p class="detail">{{ item.ProviceCityArea }}</p>
              <p class="house">{{ item.Address }} ({{ item.HouseNumber }})</p>
            </div>
            <div class="active-icon" v-if="AddressCheckedId == item.Id">
              <i class="el-icon-check"></i>
            </div>
          </div>
        </div>
      </section>

      <section class="section-box">
        <div class="section-title"><i class="el-icon-shopping-cart-2"></i> 确认商品信息</div>
        <div v-for="(item, index) in OrderList" :key="index" class="order-group">
          <div class="shop-bar">
            <el-avatar :size="30" :src="item.ShopDto.LogoCover"></el-avatar>
            <span class="shop-name">{{ item.ShopDto.Name }}</span>
          </div>

          <el-table :data="item.OrderDet" class="custom-table" border>
            <el-table-column label="商品预览" width="120" align="center">
              <template slot-scope="scope">
                <el-image :src="scope.row.GoodDto.Cover" fit="cover" class="table-good-img">
                </el-image>
              </template>
            </el-table-column>
            <el-table-column label="商品名称" min-width="200">
              <template slot-scope="scope">
                <div class="good-info-name">{{ scope.row.GoodDto.Name }}</div>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120" align="center">
              <template slot-scope="scope">
                <span class="unit-price">￥{{ scope.row.GoodDto.Price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="160" align="center">
              <template slot-scope="scope">
                <el-input-number 
                  v-model="scope.row.Qty" 
                  @change="QtyChange()" 
                  :min="1"
                  :max="scope.row.GoodDto.Stock" 
                  size="small">
                </el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120" align="center">
              <template slot-scope="scope">
                <span class="sub-total">￥{{ (scope.row.Qty * scope.row.GoodDto.Price) | toFixed2 }}</span>
              </template>
            </el-table-column>
          </el-table>

          <div class="order-footer-tools">
            <div class="pickup-section">
              <el-checkbox v-model="item.IsSelfPickup" border size="small">到店自提</el-checkbox>
              <transition name="el-zoom-in-top">
                <div v-show="item.IsSelfPickup" class="time-picker-inline">
                  <el-date-picker 
                    v-model="item.SelfPickupTime" 
                    type="datetime" 
                    placeholder="预计自提时间"
                    size="small"
                    value-format="yyyy-MM-dd HH:mm:ss">
                  </el-date-picker>
                </div>
              </transition>
            </div>
            <div class="remark-section">
              <el-input 
                placeholder="买家留言（选填）" 
                v-model="item.Remark" 
                maxlength="200" 
                show-word-limit
                prefix-icon="el-icon-chat-dot-round"
                size="small">
              </el-input>
            </div>
          </div>
        </div>
      </section>

      <section class="section-box">
        <div class="section-title"><i class="el-icon-bank-card"></i> 支付方式</div>
        <div class="pay-method-grid">
          <div 
            class="pay-card" 
            :class="{ 'active': PayType == '微信支付' }" 
            @click="PaySelect('微信支付')"
          >
            <img src="../../assets/微信支付.png" alt="微信支付">
            <span>微信支付</span>
          </div>
          <div 
            class="pay-card" 
            :class="{ 'active': PayType == '支付宝支付' }" 
            @click="PaySelect('支付宝支付')"
          >
            <img src="../../assets/支付宝支付.png" alt="支付宝支付">
            <span>支付宝支付</span>
          </div>
          <div 
            class="pay-card" 
            :class="{ 'active': PayType == '银行卡支付' }" 
            @click="PaySelect('银行卡支付')"
          >
            <img src="../../assets/银行卡支付.png" alt="银行卡支付">
            <span>银行卡支付</span>
          </div>
        </div>
      </section>

      <div class="submit-bar">
        <div class="price-info">
          <span class="label">应付总额：</span>
          <span class="symbol">￥</span>
          <span class="amount">{{ TotalMoney }}</span>
        </div>
        <el-button type="primary" class="submit-btn" @click="CreateOrder()">下 单 支 付</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
export default {
    name: "ToOrder",
    filters: {
      toFixed2(val) {
        return Number(val).toFixed(2)
      }
    },
    computed: {
        ...mapGetters([
            'Token', 'UserInfo', 'RoleType', 'HasUserInfo', 'ColumnType', "UserId"
        ])
    },
    data() {
        return {
            active: 1,
            AddressCheckedId: undefined, // 默认不选中
            UserAddressList: [],
            OrderList: [],
            TotalMoney: 0,
            PayType: undefined,
            PayMoney: 0,
        };
    },
    created() {
        let tick = this.$route.query.tick;
        let dataJsonString = localStorage.getItem(tick);
        let dataJsonObj = JSON.parse(dataJsonString) || [];
        
        dataJsonObj.forEach(item => {
            item.IsSelfPickup = false;
            item.SelfPickupTime = '';
        });
        this.OrderList = dataJsonObj;
        this.SummaryCaculate();
        this.GetUserAddressList();
    },
    methods: {
        goBack() {
            this.$router.go(-1);
        },
        async GetUserAddressList() {
            let { Data: { Items } } = await this.$Post("/UserAddress/List", { BelongUserId: this.UserId })
            this.UserAddressList = Items;
            // 注释掉：默认不选中任何地址
            // if(Items.length > 0) this.AddressCheckedId = Items[0].Id;
        },
        async ToEditAddress() {
            this.$router.push({ path: '/Front/MyUserAddress' });
        },
        async SelectAddress(item) {
            this.AddressCheckedId = item.Id;
        },
        async QtyChange() {
            this.SummaryCaculate();
        },
        async SummaryCaculate() {
            let orderDets = this.OrderList.map(x => x.OrderDet).flat();
            let totalMoney = 0;
            orderDets.forEach(x => {
              totalMoney += x.GoodDto.Price * x.Qty;
            });
            this.TotalMoney = parseFloat(totalMoney).toFixed(2);
            this.PayMoney = this.TotalMoney;
        },
        async PaySelect(payType) {
            this.PayType = payType;
        },
        async CreateOrder() {
            // 校验：未选择地址
            if (!this.AddressCheckedId) {
                this.$message.warning('请选择收货地址');
                return;
            }
            // 校验：未选择支付方式
            if (!this.PayType) {
                this.$message.warning('请选择支付方式');
                return;
            }
            let selectAddress = this.UserAddressList.find(x => x.Id == this.AddressCheckedId);
            let body = [];
            for (let orderItem of this.OrderList) {
                let orderInfo = {
                    UserId: this.UserId,
                    ShopUserId: orderItem.ShopDto.UserId,
                    ShopId: orderItem.ShopDto.Id,
                    PayType: this.PayType,
                    TotalMoney: this.TotalMoney,
                    ReceiveAddress: `${selectAddress.ProviceCityArea} ${selectAddress.Address} [门牌号]:${selectAddress.HouseNumber}`,
                    ReceivePhone: selectAddress.Phone,
                    ReceiveName: selectAddress.Name,
                    Remark: orderItem.Remark,
                    SelfPickupTime: orderItem.SelfPickupTime,
                    IsSelfPickup: orderItem.IsSelfPickup,
                    OrderDets: orderItem.OrderDet.map(det => ({
                        GoodId: det.GoodDto.Id,
                        Qty: det.Qty,
                        GoodDto: det.GoodDto,
                        Price: det.GoodDto.Price,
                        BuyCardId: det.BuyCardId
                    }))
                };
                body.push(orderInfo);
            }
            
            let { Success, Data: PayOrderNo } = await this.$Post("/OrderInfo/ToOrder", body);
            if (Success) {
                if (this.PayType == "支付宝支付") {
                    await this.AliPaySubmit(PayOrderNo);
                } else {
                    this.$message.success("下单成功!");
                    this.$router.replace({ path: "/Front/MyOrderList" });
                }
            }
        },
        async AliPaySubmit(payOrderNo) {
            let { Data: requestContent } = await this.$Post(`/OrderInfo/AliPay`, { 
              PayOrderNo: payOrderNo, 
              CallBack: `http://${location.host}/#/Front/MyOrderList` 
            });
            const oldDiv = document.getElementById('payDiv');
            if (oldDiv) document.body.removeChild(oldDiv);
            
            const div = document.createElement('div');
            div.id = 'payDiv';
            div.innerHTML = requestContent;
            document.body.appendChild(div);
            document.getElementById('payDiv').getElementsByTagName('form')[0].submit();
        }
    }
}
</script>

<style scoped>
.order-page-wrapper {
  background-color: #f5f7fa;
  min-height: 100vh;
  padding: 20px 0 50px;
}

.breadcrumb-container {
  width: 1200px;
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
}

.loc-label {
  font-weight: 600;
  margin-right: 15px;
  color: #606266;
}

.main-content {
  width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-sizing: border-box;
}

.shadow-card {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
}

.steps-wrapper {
  margin: 40px 0;
  padding: 0 50px;
}

.section-box {
  margin-top: 40px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-left: 4px solid #ff4400;
  padding-left: 15px;
}

/* 地址卡片网格 */
.address-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.address-card {
  width: 270px;
  height: 160px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 15px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
  background: #fff;
}

.address-card:hover {
  border-color: #ff4400;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.address-card.is-active {
  border-color: #ff4400;
  background: #fffdfb;
}

.card-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.user-name {
  font-weight: bold;
  font-size: 16px;
  color: #333;
}

.user-tag {
  background: #fdf6ec;
  color: #e6a23c;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

.card-body p {
  margin: 5px 0;
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

.active-icon {
  position: absolute;
  right: -1px;
  bottom: -1px;
  width: 30px;
  height: 30px;
  background: #ff4400;
  clip-path: polygon(100% 0, 0 100%, 100% 100%);
  border-radius: 0 0 8px 0;
}

.active-icon i {
  color: #fff;
  position: absolute;
  right: 2px;
  bottom: 2px;
  font-size: 12px;
}

/* 订单部分 */
.order-group {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;
}

.shop-bar {
  background: #f9fafc;
  padding: 12px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid #ebeef5;
}

.shop-name {
  font-weight: 600;
  color: #303133;
}

.table-good-img {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  border: 1px solid #f0f0f0;
}

.unit-price {
  color: #606266;
}

.sub-total {
  color: #ff4400;
  font-weight: bold;
  font-size: 16px;
}

.order-footer-tools {
  padding: 20px;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pickup-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.remark-section {
  width: 400px;
}

/* 支付方式 */
.pay-method-grid {
  display: flex;
  gap: 20px;
}

.pay-card {
  width: 180px;
  height: 60px;
  border: 2px solid #f0f0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.pay-card img {
  width: 24px;
  height: 24px;
}

.pay-card span {
  font-size: 14px;
  font-weight: 500;
}

.pay-card:hover {
  border-color: #dcdfe6;
}

.pay-card.active {
  border-color: #ff4400;
  background: rgba(255, 68, 0, 0.05);
}

/* 底部结算栏 */
.submit-bar {
  margin-top: 50px;
  border-top: 2px solid #f0f2f5;
  padding-top: 30px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.price-info {
  margin-bottom: 20px;
}

.price-info .label {
  font-size: 16px;
  color: #666;
}

.price-info .symbol {
  color: #ff4400;
  font-size: 18px;
  font-weight: bold;
}

.price-info .amount {
  color: #ff4400;
  font-size: 32px;
  font-weight: 800;
}

.submit-btn {
  width: 240px;
  height: 50px;
  font-size: 18px;
  font-weight: bold;
  letter-spacing: 2px;
  border-radius: 25px;
  box-shadow: 0 6px 12px rgba(255, 68, 0, 0.3);
}
</style>