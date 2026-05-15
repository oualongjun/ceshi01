<template>
    <div class="app-container">
        <el-card class="box-card">            
            <div slot="header" class="clearfix">
          		   <el-button type="primary" size="mini" icon="el-icon-search" @click="SearchClick">搜 索</el-button>
                <el-button type="warning" size="mini" @click="ResetClick" icon="el-icon-s-promotion">重 置</el-button>
            </div>
            <div class="tb-body">
                <el-form ref="searchFormRef" :model="searchForm" :inline="true" label-width="120px" :style="`flex:1;`">
                    <el-form-item label="姓名" prop="Name">
                        <el-input v-model.trim="searchForm.Name"  placeholder="请输入姓名"  :clearable="true"></el-input>
                    </el-form-item>
                    <el-form-item label="性别" prop="Sex">
                        <el-input v-model.trim="searchForm.Sex"  placeholder="请输入性别"  :clearable="true"></el-input>
                    </el-form-item>
                    <el-form-item label="民族" prop="Nation">
                        <el-input v-model.trim="searchForm.Nation"  placeholder="请输入民族"  :clearable="true"></el-input>
                    </el-form-item>
                    <el-form-item label="编号" prop="No">
                        <el-input v-model.trim="searchForm.No"  placeholder="请输入编号"  :clearable="true"></el-input>
                    </el-form-item>
                    <el-form-item label="省市区" prop="ProviceCityArea">
                        <el-input v-model.trim="searchForm.ProviceCityArea"  placeholder="请输入省市区"  :clearable="true"></el-input>
                    </el-form-item>
                    <el-form-item label="出生年月">
                        <el-date-picker v-model="searchForm.BirthDateRange" type="daterange" start-placeholder="开始出生年月"
                            end-placeholder="结束出生年月" :default-time="['00:00:00']" value-format="yyyy-MM-dd HH:mm:ss ">
                        </el-date-picker>                                       
                    </el-form-item>                
                    <el-form-item label="内容" prop="Content">
                        <el-input v-model.trim="searchForm.Content"  placeholder="请输入内容"  :clearable="true"></el-input>
                    </el-form-item>
                </el-form>
            </div>

        </el-card>


        <el-dialog  :title="formData.Id ? '修改传人' : '添加传人'"   :visible.sync="editorShow" width="50%" :lock-scroll="true" height="800px">
            <el-form v-if="editorShow == true" ref="editModalForm" :rules="editModalFormRules" :model="formData"
                label-width="140px" size="mini">
                 <el-row :gutter="10" class="EditFromBody"   style="max-height: 600px;overflow-y: scroll"  >               
                    <el-col :span="24">
                        <el-form-item label="姓名" prop="Name">
                            <el-input type="text" v-model.trim="formData.Name"  placeholder="请输入姓名"     :clearable="true"></el-input>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="编号" prop="No">
                            <el-input type="text" v-model.trim="formData.No"  placeholder="请输入编号"     :clearable="true"></el-input>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="头像" prop="ImageUrls">
                           <UploadImages :limit="1" v-model="formData.ImageUrls"></UploadImages>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="出生年月" prop="BirthDate">
                            <el-date-picker v-model="formData.BirthDate" align="right" type="date" placeholder="选择时间" value-format="yyyy-MM-dd HH:mm:ss">
                            </el-date-picker>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="性别" prop="Sex">
                            <el-input type="text" v-model.trim="formData.Sex"  placeholder="请输入性别"     :clearable="true"></el-input>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="民族" prop="Nation">
                            <el-input type="text" v-model.trim="formData.Nation"  placeholder="请输入民族"     :clearable="true"></el-input>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="省市区" prop="ProviceCityArea">
                            <AddressSelect v-model="formData.ProviceCityArea"></AddressSelect>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="内容" prop="Content">
                             <AIRichText v-model="formData.Content" ></AIRichText>
                        </el-form-item>
                    </el-col>
                </el-row>


                <el-row type="flex" justify="end" align="bottom">
                    <el-form-item>
                        <el-button type="primary" plain @click="CreateOrEditForm()">确 定</el-button>
                        <el-button @click="editorShow = false">取 消</el-button>
                    </el-form-item>
                </el-row>
            </el-form>

        </el-dialog>


        <PaginationTable ref="PaginationTableId" url="/Inheritor/List" :column="dataColum" :where="where">
            <template v-slot:header>
                <el-button type="primary" size="mini"  plain icon="el-icon-edit" @click="ShowEditModal()">新 增</el-button>
                <el-button type="danger"  size="mini" icon="el-icon-delete" @click="ShowBatchDeleteModal()">批 量 删 除</el-button>
 				 </template>
            <template v-slot:Operate="scope">
                <el-button class="margin-top-xs" type="primary" size="mini"  @click="ShowEditModal(scope.row.Id)">修 改</el-button>
                <el-button class="margin-top-xs" type="danger" size="mini" @click="ShowDeleteModal(scope.row.Id)">删 除</el-button>
            </template>
        </PaginationTable>
    </div>
</template>
    
<script>
import store from '@/store';
import { mapGetters } from 'vuex'
import moment from 'moment'
import AddressSelect from '@/components/Select/AddressSelect.vue';
export default {
    name: "InheritorList",
 	 computed: {
        ...mapGetters([
            'Token', 'UserInfo', 'RoleType', 'HasUserInfo', 'ColumnType', "UserId"
        ])
    },
    components: {
        AddressSelect
    },
    data() {
		   
        return {
            where:{}, 
            searchForm: {},//搜索定义的数据对象
            dataColum: [
                {
                    key: "Id",
                    hidden: true,

                },
               {
                    key: "Name",
                    title: "姓名",
							  width: "160px",
							                   	  
                    type: store.getters.ColumnType.SHORTTEXT, 
                },
               {
                    key: "ImageUrls",
                    title: "头像",
                    type:store.getters.ColumnType.IMAGES,
                },
               {
                    key: "Content",
                    title: "内容",
                    width: "140px",
                    type: store.getters.ColumnType.RICHTEXT,
                },
               {
                    key: "Sex",
                    title: "性别",
							  width: "160px",
							                   	  
                    type: store.getters.ColumnType.SHORTTEXT, 
                },
               {
                    key: "Nation",
                    title: "民族",
							  width: "160px",
							                   	  
                    type: store.getters.ColumnType.SHORTTEXT, 
                },
               {
                    key: "No",
                    title: "编号",
							  width: "160px",
							                   	  
                    type: store.getters.ColumnType.SHORTTEXT, 
                },
               {
                    key: "BirthDate",
                    title: "出生年月",
               		  width: "140px",
                    type: store.getters.ColumnType.DATE,
                },
               {
                    key: "ProviceCityArea",
                    title: "省市区",
							  width: "160px",
							                   	  
                    type: store.getters.ColumnType.SHORTTEXT, 
                },
                {
                    title: "操作",
                  	  width:"300px",
                    key: "Operate",
                    type: store.getters.ColumnType.USERDEFINED,
                },
            ],
            editModalFormRules: {
              "Name":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
              "No":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
              "ImageUrls":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
              "BirthDate":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
              "Sex":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
              "Nation":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
              "ProviceCityArea":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
              "Content":[
                { required: true, message: '该项为必填项', trigger: 'blur' },
              ],           
            },
            formData: {

            },//保存或者修改定义的数据对象
            editorShow: false,

        };
    },
    created() {

    },
    methods: {
        //修改属性
        async UpdateEntityAsync(Id, title, data) {
            let { Data } = await this.$PostSigleUpdate(`/Inheritor/Get`, `/Inheritor/CreateOrEdit`, Id, title, data);

            this.$refs.PaginationTableId.Reload(this.searchForm);
        },
        /**
         * 点击新增或者编辑的时候会触发
         */
        async ShowEditModal(Id) {

            let { Data } = await this.$Post(`/Inheritor/Get`, { Id: Id });
            this.formData = Data;
            
            this.editorShow = true;

        },
        /**
         * 点击保存的时候会触发
         */
        async CreateOrEditForm() {
         
            this.$refs.editModalForm.validate(async valid => {
                if (valid) {
                    var { Success } = await this.$Post(`/Inheritor/CreateOrEdit`, this.formData);
                  
                    if (Success) {
                        this.editorShow = false;
                        this.$refs.PaginationTableId.Reload(this.searchForm);
                    }
                }
            })
        },
        /**
         * 单个删除的时候会触发
         */
        async ShowDeleteModal(Id) {
            await this.$PostDelete(`/Inheritor/Delete`, { Id: Id });
       		   this.$refs.PaginationTableId.Reload(this.searchForm);
        },
        /**
         * 批量删除的时候会触发
         */
        async ShowBatchDeleteModal() {
            var ids = this.$refs.PaginationTableId.GetSelectionRow().map(x => x.Id);
            if (ids.length == 0) {
                this.$message.error("你选择需要删除的记录");
                return;
            }
            await this.$PostDelete(`/Inheritor/BatchDelete`, { Ids: ids });
       		
            this.$refs.PaginationTableId.Reload(this.searchForm);
        },
        /**
         * 点击表格搜索按钮会触发
         */
        async SearchClick() {
            this.$refs.PaginationTableId.Reload(this.searchForm);
        },
        /**
         * 点击清空表单会触发
         */
        async ResetClick() {
            this.searchForm = {};
            this.$refs.PaginationTableId.Reload(this.searchForm);
        },

        


    },
};
</script>
    