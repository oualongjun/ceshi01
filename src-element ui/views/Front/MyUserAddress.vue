<template>
  <div class="address-management">
    <div class="breadcrumb-wrapper">
      <span class="location-label">您当前的位置:</span>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/Front/PersonCenter' }">个人中心</el-breadcrumb-item>
        <el-breadcrumb-item>收货地址管理</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="action-header">
      <el-page-header @back="goBack()" content="管理收货地址" />
      <el-button 
        type="primary" 
        icon="el-icon-plus" 
        @click="ShowEditModal()"
        round>
        添加新地址
      </el-button>
    </div>

    <div class="main-content-card">
      <Pagination 
        url="/UserAddress/List" 
        ref="PaginationTableId" 
        :where="{ BelongUserId: UserId }"
      >
        <template v-slot:content="{ data }">
          <div class="address-grid">
            <div 
              class="address-card" 
              v-for="(item, index) in data" 
              :key="index"
            >
              <div class="card-body" @click="ShowEditModal(item.Id)">
                <div class="user-info">
                  <span class="user-name">{{ item.Name }}</span>
                  <el-tag size="mini" effect="plain" :type="item.Sex === '男' ? '' : 'danger'">
                    {{ item.Sex }}
                  </el-tag>
                </div>
                
                <div class="contact-info">
                  <i class="el-icon-phone-outline"></i> {{ item.Phone }}
                </div>
                
                <div class="location-detail">
                  <div class="region-text">{{ item.ProviceCityArea }}</div>
                  <div class="address-text">{{ item.Address }}</div>
                  <div class="house-tag">门牌号: {{ item.HouseNumber }}</div>
                </div>
              </div>

              <div class="card-actions">
                <el-button type="text" icon="el-icon-edit" @click="ShowEditModal(item.Id)">编辑</el-button>
                <el-divider direction="vertical"></el-divider>
                <el-button type="text" class="delete-link" icon="el-icon-delete" @click.stop="ShowDeleteModal(item.Id)">删除</el-button>
              </div>
            </div>
          </div>
        </template>
      </Pagination>
    </div>

    <el-dialog 
      :title="formData.Id ? '编辑收货地址' : '新增收货地址'" 
      :visible.sync="editorShow" 
      width="45%" 
      custom-class="address-dialog"
      :close-on-click-modal="false"
    >
      <el-form 
        v-if="editorShow" 
        ref="editModalForm" 
        :rules="editModalFormRules" 
        :model="formData"
        label-position="top"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收货人姓名" prop="Name">
              <el-input v-model.trim="formData.Name" placeholder="请填写姓名" prefix-icon="el-icon-user"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="Phone">
              <el-input v-model.trim="formData.Phone" placeholder="请填写手机号" prefix-icon="el-icon-mobile-phone"></el-input>
            </el-form-item>
          </el-col>
          
          <el-col :span="24">
            <el-form-item label="所在地区" prop="ProviceCityArea">
              <AddressSelect v-model="formData.ProviceCityArea" style="width:100%"></AddressSelect>
            </el-form-item>
          </el-col>

          <el-col :span="12">
             <el-form-item label="性别" prop="Sex">
              <el-radio-group v-model="formData.Sex">
                <el-radio-button label="男">男</el-radio-button>
                <el-radio-button label="女">女</el-radio-button>
                <el-radio-button label="保密">保密</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="门牌号" prop="HouseNumber">
              <el-input v-model.trim="formData.HouseNumber" placeholder="例如：12号楼1单元101"></el-input>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="详细地址" prop="Address">
              <el-input type="textarea" :rows="3" v-model.trim="formData.Address" placeholder="街道、小区等详细地址"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <span slot="footer" class="dialog-footer">
        <el-button @click="editorShow = false">取 消</el-button>
        <el-button type="primary" @click="CreateOrEditForm()">保存地址</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import Pagination from "@/components/Pagination/PaginationBox.vue";
import AddressSelect from '@/components/Select/AddressSelect.vue';
import { mapGetters } from 'vuex';

export default {
  name: "MyUserAddress",
  components: {
    AddressSelect,
    Pagination
  },
  computed: {
    ...mapGetters(['UserId'])
  },
  data() {
    return {
      searchForm: {},
      editorShow: false,
      formData: {},
      editModalFormRules: {
        Name: [{ required: true, message: '请输入收货姓名', trigger: 'blur' }],
        Phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              const reg = /^1[3456789]\d{9}$/;
              if (!value || !reg.test(value)) {
                callback(new Error('手机号格式不正确'));
              } else {
                callback();
              }
            }, trigger: 'blur'
          },
        ],
        ProviceCityArea: [{ required: true, message: '请选择省市区', trigger: 'change' }],
        Address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
        Sex: [{ required: true, message: '请选择性别', trigger: 'change' }],
        HouseNumber: [{ required: true, message: '请输入门牌号', trigger: 'blur' }],
      }
    };
  },
  methods: {
    goBack() {
      this.$router.go(-1);
    },
    async ShowEditModal(Id) {
      let { Data } = await this.$Post(`/UserAddress/Get`, { Id: Id });
      // 如果是新增，初始化一个空对象
      if(!Id) {
        this.formData = { Sex: '男', BelongUserId: this.UserId };
      } else {
        Data.BelongUserId = this.UserId;
        this.formData = Data;
      }
      this.editorShow = true;
    },
    async CreateOrEditForm() {
      this.$refs.editModalForm.validate(async valid => {
        if (valid) {
          const { Success } = await this.$Post(`/UserAddress/CreateOrEdit`, this.formData);
          if (Success) {
            this.editorShow = false;
            this.$message.success('保存成功');
            this.$refs.PaginationTableId.Reload(this.searchForm);
          }
        }
      })
    },
    async ShowDeleteModal(Id) {
      try {
        await this.$confirm('确定要删除这个地址吗？', '提示', { type: 'warning' });
        await this.$PostDelete(`/UserAddress/Delete`, { Id: Id });
        this.$message.success('删除成功');
        this.$refs.PaginationTableId.Reload(this.searchForm);
      } catch (e) {
        // 取消删除
      }
    }
  }
};
</script>

<style scoped lang="scss">
.address-management {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;

  // 面包屑
  .breadcrumb-wrapper {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    background: #fff;
    padding: 12px 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
    
    .location-label {
      font-weight: 600;
      margin-right: 15px;
      color: #606266;
      font-size: 14px;
    }
  }

  // 头部操作栏
  .action-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: #fff;
    padding: 15px 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    border-left: 4px solid #409eff;
  }

  // 地址网格布局
  .address-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
    padding: 10px 0;
  }

  // 地址卡片美化
  .address-card {
    background: #fff;
    border-radius: 12px;
    border: 1px solid #ebeef5;
    transition: all 0.3s cubic-bezier(.25,.8,.25,1);
    position: relative;
    overflow: hidden;
    display: flex;
    flex-direction: column;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 10px 20px rgba(0,0,0,0.1);
      border-color: #409eff;
    }

    .card-body {
      padding: 20px;
      cursor: pointer;
      flex-grow: 1;

      .user-info {
        display: flex;
        align-items: center;
        margin-bottom: 12px;
        
        .user-name {
          font-size: 18px;
          font-weight: bold;
          color: #303133;
          margin-right: 10px;
        }
      }

      .contact-info {
        color: #606266;
        font-size: 14px;
        margin-bottom: 15px;
        display: flex;
        align-items: center;
        i { margin-right: 5px; color: #409eff; }
      }

      .location-detail {
        font-size: 13px;
        color: #909399;
        line-height: 1.6;

        .region-text {
          color: #303133;
          font-weight: 500;
        }
        
        .address-text {
          margin: 4px 0;
        }

        .house-tag {
          display: inline-block;
          background: #f0f2f5;
          padding: 2px 8px;
          border-radius: 4px;
          margin-top: 5px;
        }
      }
    }

    .card-actions {
      border-top: 1px solid #f2f6fc;
      padding: 10px 20px;
      background: #fafafa;
      display: flex;
      justify-content: flex-end;
      align-items: center;

      .delete-link {
        color: #f56c6c;
        &:hover { color: #ff8989; }
      }
    }
  }
}

// 弹窗表单样式
.address-dialog {
  .el-form-item {
    margin-bottom: 18px;
  }
}
</style>