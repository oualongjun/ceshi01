<template>
    <div class="register-container">
        <!-- 注册区域（保留所有原有功能，与登录页格式统一） -->
        <div class="register-box-wrapper animate__animated animate__fadeInRight">
            <div class="register-box">
                <div class="register-header">
                    <!-- 调整标题层级，非遗文化分享平台字体更大且为棕黄色 -->
                    <h2 class="register-subtitle">非遗文化分享平台</h2>
                    <h3 class="register-title">注册</h3>
                </div>

                <!-- 核心修改：将label-position改为top，实现验证码标签与输入框换行（与登录页一致） -->
                <el-form ref="loginForm" :model="formData" :rules="rules" label-position="top">
                    <!-- 给所有表单项添加紧凑类 -->
                    <el-form-item label="账号" prop="UserName" class="compact-form-item">
                        <el-input v-model.trim="formData.UserName" placeholder="请输入账号" prefix-icon="el-icon-user" />
                    </el-form-item>

                    <el-form-item label="密码" prop="Password" class="compact-form-item">
                        <el-input v-model.trim="formData.Password" type="password" placeholder="请输入密码"
                            prefix-icon="el-icon-lock" show-password />
                    </el-form-item>

                    <el-form-item label="邮箱" prop="Email" class="compact-form-item">
                        <el-input v-model.trim="formData.Email" placeholder="请输入邮箱" prefix-icon="el-icon-message" />
                    </el-form-item>

                    <el-form-item label="联系方式" prop="PhoneNumber" class="compact-form-item">
                        <el-input v-model.trim="formData.PhoneNumber" placeholder="请输入联系方式" prefix-icon="el-icon-phone" />
                    </el-form-item>

                    <el-form-item label="姓名" prop="Name" class="compact-form-item">
                        <el-input v-model.trim="formData.Name" placeholder="请输入姓名" prefix-icon="el-icon-user" />
                    </el-form-item>

                    <!-- 给验证码表单项添加专属类，优化警告提示（与登录页一致布局） -->
                    <el-form-item label="验证码" prop="Code" class="compact-form-item verify-form-item">
                        <div class="verify-code">
                            <!-- 验证码输入框缩短（与登录页一致） -->
                            <el-input v-model.trim="formData.Code" placeholder="请输入验证码" class="verify-input" />
                            <div class="code-img">
                                <ValidCode ref="ValidCode" />
                            </div>
                        </div>
                    </el-form-item>

                    <!-- 注册按钮项单独添加紧凑类 -->
                    <el-form-item class="compact-form-item register-btn-item">
                        <el-button type="primary" class="register-btn" @click="RegisterBtn">
                            立即注册
                        </el-button>
                    </el-form-item>
                </el-form>

                <div class="register-footer">
                    <div class="login-link">
                        <span>已有账号？</span>
                        <RouterLink to="/Login" class="link">立即登录</RouterLink>
                    </div>
                    <RouterLink to="/ForgetPassword" class="link">忘记密码？</RouterLink>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import ValidCode from '@/components/Code/canvas.vue';
export default {
    components: {
        ValidCode: ValidCode
    },
    data() {
        return {
            formData: {
                UserName: '',
                Password: '',
                RoleType: "2",
                Code: "",
                Email: "",
                PhoneNumber: "",
                Name: ""
            },
            roleOptions: [],
            rules: {
                UserName: [
                    { required: true, message: '请输入账号', trigger: 'blur' },
                ],
                Password: [
                    { required: true, message: '请输入密码', trigger: 'blur' },
                ],
                "Email": [
                    { required: true, message: '该项为必填项', trigger: 'blur' },
                ],
                "ImageUrls": [
                    { required: true, message: '该项为必填项', trigger: 'blur' },
                ],
                "Name": [
                    { required: true, message: '该项为必填项', trigger: 'blur' },
                ],

                "PhoneNumber": [
                    { required: true, message: '该项为必填项', trigger: 'blur' },
                    {
                        validator: (rule, value, callback) => {
                            var reg = /^1[34578]\d{9}$/;
                            if (!value || !reg.test(value)) {
                                callback(new Error('请输入正确的手机号'));
                            }
                            else {
                                callback();
                            }
                        }, trigger: 'blur'
                    },
                ],
                Code: [
                    { required: true, message: '请输入验证码', trigger: 'blur' },
                    {
                        validator: (rule, value, callback) => {
                            let identifyCode = this.$refs.ValidCode.getCode();

                            if (value != identifyCode) {
                                callback(new Error('请输入正确的验证码'));
                            } else {
                                callback();
                            }
                        }, trigger: 'blur'
                    }
                ]
            }
        }

    },
    created() {
        this.GetRoleTypeApi();
    },
    methods: {
        async GetRoleTypeApi() {
            let { Data: { Items } } = await this.$Post("/Select/RoleType");

            this.roleOptions = Items
            console.log(this.roleOptions)
        },
        RegisterBtn() {
            this.$refs.loginForm.validate(async (valid) => {
                if (valid) {

                    let res = await this.$Post("/User/Register", this.formData)
                    console.log(res);
                    if (res.Success) {
                        this.$message.success("注册成功!");
                        this.$router.push({
                            path: "/Login"
                        })
                    }
                    else {

                        this.$refs.ValidCode.refreshCode();
                    }
                } else {
                    this.$message.error("注册验证不通过")
                    this.$refs.ValidCode.refreshCode();
                    return false;
                }
            });
        }
    }
}
</script>

<style scoped lang="scss">
/* 核心修复：解决头部尾部不可见问题 */
.register-container {
    display: flex;
    min-height: 100vh; /* 改为最小高度，避免内容超出被截断 */
    width: 100%;
    overflow: visible; /* 移除overflow: hidden，允许内容完整显示 */
    /* 与登录页统一：背景图无暗处理 */
    background-image: url('@/assets/login1.jpg');
    background-size: cover;
    background-position: center;
    position: relative;
    padding: 3vh 2vw; /* 添加上下左右内边距，预留头部尾部显示空间 */
    box-sizing: border-box; /* 内边距计入总宽度/高度，不超出视口 */
}

/* 注册框外层容器 - 实现居中布局，与登录页格式统一 */
.register-box-wrapper {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    /* 移除原有padding，避免额外撑开，改用容器内边距 */
    position: relative;
    z-index: 2; /* 确保注册框在背景上层 */
}

/* 缩小注册框：与登录页保持一致尺寸，修复不可见问题 */
.register-box {
    width: 65%; /* 从80%缩小到65%，与登录页统一 */
    max-width: 380px; /* 从460px缩小到380px，与登录页统一 */
    padding: 2.5vh 1.8vw; /* 适度内边距，避免内容挤压 */
    /* 与登录页统一：半透明背景+毛玻璃效果 */
    background: rgba(255, 255, 255, 0.8);
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
    backdrop-filter: blur(10px);
    box-sizing: border-box; /* 内边距不超出盒子宽度 */
}

.register-header {
    text-align: center;
    margin-bottom: 1.8vh; /* 适度缩小间距，保持紧凑 */

    /* 注册标题样式：字体小于平台名称，与登录页格式统一 */
    .register-title {
        font-size: 1.5vw; /* 从1.8vw缩小，与登录页统一 */
        color: #333;
        margin-bottom: 0.5vh; /* 缩小间距，避免头部溢出 */
        @media (max-width: 768px) {
            font-size: 18px; /* 移动端适配，与登录页统一 */
        }
    }

    /* 非遗文化分享平台样式：棕黄色 + 更大字体，与登录页格式统一 */
    .register-subtitle {
        color: #c79b67; /* 统一棕黄色，可按需调整 */
        font-size: 2vw; /* 从2.5vw缩小，与登录页统一 */
        margin-bottom: 0.5vh; /* 缩小间距，避免头部溢出 */
        font-weight: 600; /* 字体加粗更醒目 */
        @media (max-width: 768px) {
            font-size: 24px; /* 移动端适配，与登录页统一 */
        }
    }
}

/* 核心：紧凑表单项样式，缩小各项间距，避免内容挤压（与登录页一致） */
.compact-form-item {
    margin-bottom: 1vh !important; /* 大幅缩小表单项上下间距 */
    label {
        margin-bottom: 0.3vh !important; /* 缩小标签与输入框间距 */
        font-size: 0.8vw; /* 缩小标签字体，避免溢出 */
        @media (max-width: 768px) {
            font-size: 12px; /* 移动端适配 */
        }
    }
    .el-input {
        height: 36px; /* 缩小输入框高度，保持紧凑 */
        input {
            font-size: 0.7vw; /* 缩小输入框文字 */
            @media (max-width: 768px) {
                font-size: 12px; /* 移动端适配 */
            }
        }
        .el-input__prefix {
            font-size: 0.9vw; /* 缩小图标大小 */
            @media (max-width: 768px) {
                font-size: 14px; /* 移动端适配 */
            }
        }
    }
    /* 补充：单选框样式（与登录页保持一致，备用） */
    .el-radio-group {
        .el-radio {
            margin-right: 0.8vw !important;
            font-size: 0.7vw !important;
            @media (max-width: 768px) {
                font-size: 12px !important;
                margin-right: 10px !important;
            }
        }
    }
}

/* 验证码表单项专属样式：预留警告提示空间，防止遮挡（与登录页一致） */
.verify-form-item {
    margin-bottom: 2vh !important; /* 增加底部间距，预留提示区域 */
    .el-form-item__error {
        top: -1vh !important; /* 提示显示在上方，避免溢出 */
        bottom: auto !important;
        left: 0 !important;
        font-size: 0.6vw !important;
        @media (max-width: 768px) {
            font-size: 9px !important;
            top: -0.8vh !important;
        }
    }
}

/* 注册按钮项：调整间距，避免挤压尾部（与登录页一致） */
.register-btn-item {
    margin-top: 1.5vh !important; /* 适度顶部间距，布局协调 */
    margin-bottom: 1vh !important;
}

/* 验证码栏：仅缩短输入框，保留合理间距（与登录页一致，横向排列，标签单独换行） */
.verify-code {
    display: flex;
    gap: 12px; /* 缩小间距，保持紧凑 */
    align-items: center; /* 垂直居中，避免错位 */

    /* 验证码输入框缩短（与登录页完全一致） */
    .verify-input {
        flex: none !important; /* 取消弹性拉伸 */
        width: 150px !important; /* 固定宽度，与登录页统一 */
        height: 36px; /* 与其他输入框高度一致 */
    }

    .code-img {
        flex-shrink: 0; /* 禁止缩小，避免挤压 */
        width: 80px;
        height: 36px;
    }
}

/* 注册按钮：缩小尺寸，与登录页统一 */
.register-btn {
    width: 100%;
    height: 36px; /* 从44px缩小到36px，与登录页统一 */
    font-size: 0.8vw; /* 从1vw缩小到0.8vw */
    margin-top: 0; /* 移除额外间距，靠form-item控制 */
    border-radius: 18px; /* 匹配高度，保持美观 */
    transition: all 0.3s ease;
    @media (max-width: 768px) {
        font-size: 13px; /* 移动端适配，与登录页统一 */
        height: 34px; /* 移动端进一步优化 */
        border-radius: 17px;
    }

    &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 15px rgba(0, 0, 0, 0.1);
    }
}

/* 注册底部：调整间距，确保可见（与登录页一致） */
.register-footer {
    display: flex;
    justify-content: space-between;
    margin: 1.5vh 0 0 !important; /* 适度顶部间距，避免被按钮遮挡 */
    color: #666;
    font-size: 0.65vw; /* 从0.8vw缩小，与登录页统一 */
    @media (max-width: 768px) {
        font-size: 10px; /* 移动端适配，与登录页统一 */
    }

    .link {
        color: var(--primary-color);
        text-decoration: none;
        transition: color 0.3s ease;

        &:hover {
            color: var(--primary-color-light);
        }
    }
    .login-link {
        span {
            margin-right: 0.5vw; /* 缩小文字与链接间距 */
        }
    }
}

/* 动画相关样式 - 与登录页统一，保留原有淡入效果 */
.animate__animated {
    animation-duration: 1s;
    animation-fill-mode: both;
}

.animate__fadeInRight {
    animation-name: fadeInRight;
}

@keyframes fadeInRight {
    from {
        opacity: 0;
        transform: translateX(100px);
    }

    to {
        opacity: 1;
        transform: translateX(0);
    }
}
</style>