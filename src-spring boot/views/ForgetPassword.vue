<template>
    <div class="forget-container">
        <!-- 找回密码框外层容器（与登录页login-box-wrapper格式一致） -->
        <div class="forget-box-wrapper animate__animated animate__fadeInRight">
            <div class="forget-box">
                <div class="forget-header">
                    <!-- 标题层级与登录页一致，调整字体顺序和样式 -->
                    <h2 class="forget-subtitle">非遗文化分享平台</h2>
                    <h3 class="forget-title">找回密码</h3>
                </div>

                <!-- 表单配置与登录页一致：label-position="top"，添加紧凑类 -->
                <el-form ref="loginForm" :model="formData" :rules="rules" label-position="top">
                    <el-form-item label="账号" prop="UserName" class="compact-form-item">
                        <el-input v-model.trim="formData.UserName" placeholder="请输入您的账号" prefix-icon="el-icon-user" />
                    </el-form-item>

                    <el-form-item label="邮箱" prop="Email" class="compact-form-item">
                        <el-input v-model.trim="formData.Email" placeholder="请输入您的邮箱" prefix-icon="el-icon-message" />
                    </el-form-item>

                    <el-form-item label="联系方式" prop="PhoneNumber" class="compact-form-item">
                        <el-input v-model.trim="formData.PhoneNumber" placeholder="请输入您的联系方式" prefix-icon="el-icon-phone" />
                    </el-form-item>

                    <el-form-item label="新密码" prop="Password" class="compact-form-item">
                        <el-input type="password" v-model.trim="formData.Password" placeholder="请输入您的新密码"
                            prefix-icon="el-icon-lock" show-password />
                    </el-form-item>

                    <!-- 验证码表单项：与登录页一致，添加verify-form-item专属类 -->
                    <el-form-item label="验证码" prop="Code" class="compact-form-item verify-form-item">
                        <div class="verify-code">
                            <el-input v-model.trim="formData.Code" placeholder="请输入验证码" class="verify-input" />
                            <div class="code-img">
                                <ValidCode ref="ValidCode" />
                            </div>
                        </div>
                    </el-form-item>

                    <!-- 按钮项：与登录页一致，添加forget-btn-item类实现间距调整 -->
                    <el-form-item class="compact-form-item forget-btn-item">
                        <el-button type="primary" class="forget-btn" @click="ForgetBtn">
                            确认修改
                        </el-button>
                    </el-form-item>
                </el-form>

                <!-- 底部区域：与登录页布局一致，调整文字和链接 -->
                <div class="forget-footer">
                    <div class="login-link">
                        <span>已有账号？</span>
                        <RouterLink to="/Login" class="link">返回登录</RouterLink>
                    </div>
                    <RouterLink to="/Register" class="link">立即注册</RouterLink>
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
                Email: '',
                PhoneNumber: '',
                Code: ""
            },
            rules: {
                UserName: [
                    { required: true, message: '请输入账号', trigger: 'blur' },
                ],
                Password: [
                    { required: true, message: '请输入新密码', trigger: 'blur' },
                ],
                "Email": [
                    { required: true, message: '该项为必填项', trigger: 'blur' },
                    {
                        validator: (rule, value, callback) => {
                            var reg = /^[\w-]+(\.[\w-]+)*@[\w-]+(\.[\w-]+)+$/;
                            if (!value || !reg.test(value)) {
                                callback(new Error('请输入正确邮箱'));
                            }
                            else {
                                callback();
                            }
                        }, trigger: 'blur'
                    },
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

    },
    methods: {
        ForgetBtn() {
            this.$refs.loginForm.validate(async (valid) => {
                if (valid) {
                    let res = await this.$Post("/User/ForgetPassword", this.formData)
                    console.log(res);
                    if (res.Success) {
                        this.$message.success("修改密码成功!");
                        this.$router.push({
                            path: "/Login"
                        })
                    }
                    else {
                        this.$refs.ValidCode.refreshCode();
                    }
                } else {
                    this.$message.error("验证不通过")
                    this.$refs.ValidCode.refreshCode();
                    return false;
                }
            });
        }
    }
}
</script>

<style scoped lang="scss">
/* 页面容器：与登录页login-container完全一致 */
.forget-container {
    display: flex;
    min-height: 100vh; /* 最小高度，避免内容溢出 */
    width: 100%;
    background-image: url('@/assets/login1.jpg');
    background-size: cover;
    background-position: center;
    position: relative;
    padding: 2vh 2vw; /* 内边距，避免内容顶满浏览器边缘 */
    box-sizing: border-box; /* 内边距计入总尺寸 */
}

/* 找回密码框外层容器：与登录页login-box-wrapper完全一致 */
.forget-box-wrapper {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    z-index: 2;
}

/* 找回密码框：与登录页login-box尺寸、样式完全一致 */
.forget-box {
    width: 65%; /* 与登录页一致，缩小宽度 */
    max-width: 380px; /* 与登录页一致，限制最大宽度 */
    padding: 2vh 1.5vw; /* 与登录页一致，紧凑内边距 */
    background: rgba(255, 255, 255, 0.8);
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
    backdrop-filter: blur(10px);
    box-sizing: border-box; /* 确保内边距不撑开盒子 */
}

/* 头部样式：与登录页login-header完全一致 */
.forget-header {
    text-align: center;
    margin-bottom: 1.5vh; /* 与登录页一致，紧凑间距 */

    .forget-title {
        font-size: 1.5vw; /* 与登录页一致 */
        color: #333;
        margin-bottom: 0.5vh; /* 与登录页一致 */
        @media (max-width: 768px) {
            font-size: 18px; /* 移动端适配，与登录页一致 */
        }
    }

    .forget-subtitle {
        color: #c79b67; /* 与登录页一致，棕黄色 */
        font-size: 2vw; /* 与登录页一致 */
        margin-bottom: 0.5vh; /* 与登录页一致 */
        font-weight: 600; /* 与登录页一致，加粗 */
        @media (max-width: 768px) {
            font-size: 24px; /* 移动端适配，与登录页一致 */
        }
    }
}

/* 核心：紧凑表单项样式，与登录页compact-form-item完全一致 */
.compact-form-item {
    margin-bottom: 1vh !important; /* 大幅缩小上下间距 */
    label {
        margin-bottom: 0.3vh !important; /* 缩小标签与输入框间距 */
        font-size: 0.8vw; /* 紧凑字体 */
        @media (max-width: 768px) {
            font-size: 12px; /* 移动端适配 */
        }
    }
    .el-input {
        height: 36px; /* 与登录页一致，缩小输入框高度 */
        input {
            font-size: 0.7vw; /* 紧凑文字 */
            @media (max-width: 768px) {
                font-size: 12px; /* 移动端适配 */
            }
        }
        .el-input__prefix {
            font-size: 0.9vw; /* 紧凑图标 */
            @media (max-width: 768px) {
                font-size: 14px; /* 移动端适配 */
            }
        }
    }
}

/* 验证码表单项专属样式：与登录页verify-form-item完全一致 */
.verify-form-item {
    margin-bottom: 2vh !important; /* 预留警告提示空间 */
    .el-form-item__error {
        top: -1vh !important; /* 提示显示在上方，避免遮挡 */
        bottom: auto !important;
        left: 0 !important;
        font-size: 0.6vw !important; /* 紧凑提示文字 */
        @media (max-width: 768px) {
            font-size: 9px !important;
            top: -0.8vh !important;
        }
    }
}

/* 找回密码按钮项：与登录页login-btn-item一致，实现按钮下调 */
.forget-btn-item {
    margin-top: 2vh !important; /* 与登录页一致，顶部间距调整 */
    margin-bottom: 1vh !important;
}

/* 验证码栏：与登录页完全一致，缩短输入框 */
.verify-code {
    display: flex;
    gap: 12px; /* 与登录页一致的间距 */
    align-items: center; /* 垂直居中 */

    .verify-input {
        flex: none !important; /* 取消弹性拉伸 */
        width: 150px !important; /* 与登录页一致，固定宽度 */
        height: 36px; /* 与其他输入框高度一致 */
    }

    .code-img {
        flex-shrink: 0; /* 禁止缩小 */
        width: 80px;
        height: 36px;
    }
}

/* 找回密码按钮：与登录页login-btn样式完全一致 */
.forget-btn {
    width: 100%;
    height: 36px; /* 与登录页一致，缩小高度 */
    font-size: 0.8vw; /* 紧凑文字 */
    margin-top: 0; /* 靠form-item控制间距 */
    border-radius: 18px; /* 匹配高度，圆角风格一致 */
    transition: all 0.3s ease;
    @media (max-width: 768px) {
        font-size: 13px; /* 移动端适配 */
        height: 34px; /* 移动端进一步优化 */
        border-radius: 17px;
    }

    &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 15px rgba(0, 0, 0, 0.1);
    }
}

/* 底部区域：与登录页login-footer样式完全一致 */
.forget-footer {
    display: flex;
    justify-content: space-between;
    margin: 2vh 0 0 !important; /* 与登录页一致，顶部间距调整 */
    color: #666;
    font-size: 0.65vw; /* 紧凑文字 */
    @media (max-width: 768px) {
        font-size: 10px; /* 移动端适配 */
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
            margin-right: 0.5vw; /* 与登录页一致，缩小文字与链接间距 */
        }
    }
}

/* 动画相关样式：与登录页完全一致 */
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