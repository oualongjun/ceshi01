<template>
    <div class="login-container">
        <!-- 右侧登录区域（保留所有原有功能） -->
        <div class="login-box-wrapper animate__animated animate__fadeInRight">
            <div class="login-box">
                <div class="login-header">
                    <!-- 调整标题层级，非遗文化分享平台字体更大 -->
                    <h2 class="login-subtitle">非遗文化分享平台</h2>
                    <h3 class="login-title">登录</h3>
                </div>

                <el-form ref="loginForm" :model="formData" :rules="rules" label-position="top">
                    <el-form-item label="账号" prop="UserName" class="compact-form-item">
                        <el-input v-model.trim="formData.UserName" placeholder="请输入您的账号" prefix-icon="el-icon-user" />
                    </el-form-item>

                    <el-form-item label="密码" prop="Password" class="compact-form-item">
                        <el-input v-model.trim="formData.Password" type="password" placeholder="请输入您的密码"
                            prefix-icon="el-icon-lock" show-password />
                    </el-form-item>

                    <el-form-item label="角色类型" prop="RoleType" class="compact-form-item">
                        <el-radio-group v-model="formData.RoleType">
                            <el-radio v-for="item in roleOptions" :key="item.Code" :label="item.Code">
                                {{ item.Label }}
                            </el-radio>
                        </el-radio-group>
                    </el-form-item>

                    <!-- 给验证码表单项添加专属类，用于优化警告提示空间 -->
                    <el-form-item label="验证码" prop="Code" class="compact-form-item verify-form-item">
                        <div class="verify-code">
                            <!-- 仅给输入框添加专属类，用于缩短宽度 -->
                            <el-input v-model.trim="formData.Code" placeholder="请输入验证码" class="verify-input" />
                            <div class="code-img">
                                <ValidCode ref="ValidCode" />
                            </div>
                        </div>
                    </el-form-item>

                    <!-- 登录按钮项：通过增加顶部间距实现下调 -->
                    <el-form-item class="compact-form-item login-btn-item">
                        <el-button type="primary" class="login-btn" @click="LoginBtn">
                            登录系统
                        </el-button>
                    </el-form-item>
                </el-form> <!-- 修复：补充el-form的闭合标签，之前遗漏导致报错 -->

                <!-- 登录底部：通过增加顶部间距实现下调 -->
                <div class="login-footer">
                    <div class="register-link">
                        <span>还没有账号？</span>
                        <RouterLink to="/Register" class="link">立即注册</RouterLink>
                    </div>
                    <RouterLink to="/ForgetPassword" class="link">忘记密码？</RouterLink>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import ValidCode from '@/components/Code/canvas.vue';
import store from '@/store';
export default {
    components: {
        ValidCode: ValidCode
    },
    data() {
        return {
            formData: {
                UserName: '',
                Password: '',
                RoleType: "",
                Code: ""
            },
            roleOptions: [],
            rules: {
                UserName: [
                    { required: true, message: '请输入账号', trigger: 'blur' },
                ],
                Password: [
                    { required: true, message: '请输入密码', trigger: 'blur' },
                ],
                RoleType: [
                    { required: true, message: '请选择角色', trigger: 'blur' },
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

        },
        LoginBtn() {
            this.$refs.loginForm.validate(async (valid) => {
                if (valid) {

                    let res = await store.dispatch("Login", this.formData);
                    if (res.Success) {
                        this.$message.success("登录成功!");
                        this.$router.push({
                            path: "/Admin"
                        })

                    }

                } else {
                    this.$message.error("登录验证不通过")

                    return false;
                }
            });
        }
    }
}
</script>

<style scoped lang="scss">
/* 页面容器：移除溢出隐藏，添加内边距确保头部底部可视 */
.login-container {
    display: flex;
    min-height: 100vh; /* 改为最小高度，避免内容溢出 */
    width: 100%;
    /* 移除 overflow: hidden，防止裁剪页面内容 */
    background-image: url('@/assets/login1.jpg');
    background-size: cover;
    background-position: center;
    position: relative;
    padding: 2vh 2vw; /* 添加上下左右内边距，避免内容顶满浏览器边缘 */
    box-sizing: border-box; /* 内边距计入总宽度/高度，防止溢出 */
}

/* 登录框外层容器 - 实现居中布局，保留z-index */
.login-box-wrapper {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    /* 移除原有padding，避免额外撑开高度 */
    position: relative;
    z-index: 2;
}

/* 缩小登录框：调整宽度、最大宽度和内边距 */
.login-box {
    width: 65%; /* 从80%缩小到65%，减少水平宽度 */
    max-width: 380px; /* 从460px缩小到380px，限制最大宽度 */
    padding: 2vh 1.5vw; /* 从3vh 2vw缩小到2vh 1.5vw，减少内边距 */
    background: rgba(255, 255, 255, 0.8);
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
    backdrop-filter: blur(10px);
    box-sizing: border-box; /* 确保内边距不撑开盒子 */
}

.login-header {
    text-align: center;
    margin-bottom: 1.5vh; /* 进一步缩小头部底部间距，从2vh→1.5vh */

    /* 登录标题：适当缩小字体，保持比例 */
    .login-title {
        font-size: 1.5vw; /* 从1.8vw缩小到1.5vw */
        color: #333;
        margin-bottom: 0.5vh; /* 大幅缩小标题间距，从0.8vh→0.5vh */
        @media (max-width: 768px) {
            font-size: 18px; /* 从20px缩小到18px，移动端适配 */
        }
    }

    /* 非遗文化分享平台：按比例缩小字体，保持棕黄色和加粗 */
    .login-subtitle {
        color: #c79b67;
        font-size: 2vw; /* 从2.5vw缩小到2vw */
        margin-bottom: 0.5vh; /* 大幅缩小标题间距，从0.8vh→0.5vh */
        font-weight: 600;
        @media (max-width: 768px) {
            font-size: 24px; /* 从28px缩小到24px，移动端适配 */
        }
    }

    .platform-features {
        display: flex;
        justify-content: center;
        gap: 20px;
        color: #666;
        font-size: 0.8vw;
        @media (max-width: 768px) {
            font-size: 12px;
        }
    }
}

/* 核心：紧凑表单项样式，缩小各项间距 */
.compact-form-item {
    margin-bottom: 1vh !important; /* 大幅缩小表单项上下间距，默认el-form-item间距较大 */
    label {
        margin-bottom: 0.3vh !important; /* 缩小标签与输入框的间距，从默认0.5vh→0.3vh */
        font-size: 0.8vw; /* 适当缩小标签字体，更紧凑 */
        @media (max-width: 768px) {
            font-size: 12px; /* 移动端标签字体适配 */
        }
    }
    .el-input {
        height: 36px; /* 缩小输入框高度，从默认40px→36px，更紧凑 */
        input {
            font-size: 0.7vw; /* 缩小输入框内文字大小 */
            @media (max-width: 768px) {
                font-size: 12px; /* 移动端输入框文字适配 */
            }
        }
        .el-input__prefix {
            font-size: 0.9vw; /* 缩小图标大小，更协调 */
            @media (max-width: 768px) {
                font-size: 14px; /* 移动端图标适配 */
            }
        }
    }
    .el-radio-group {
        .el-radio {
            margin-right: 0.8vw !important; /* 缩小单选框之间的间距，从默认1vw→0.8vw */
            font-size: 0.7vw; /* 缩小单选框文字大小 */
            @media (max-width: 768px) {
                font-size: 12px; /* 移动端单选框文字适配 */
                margin-right: 10px !important;
            }
        }
    }
}

/* 验证码表单项专属样式：预留警告提示空间，防止被遮挡 */
.verify-form-item {
    margin-bottom: 2vh !important; /* 增加底部间距，预留警告提示显示区域 */
    /* 强制警告提示显示在输入框上方（Element UI默认可能在下方，易被遮挡） */
    .el-form-item__error {
        top: -1vh !important; /* 向上偏移，显示在标签下方/输入框上方 */
        bottom: auto !important; /* 取消底部定位 */
        left: 0 !important;
        font-size: 0.6vw !important; /* 适当缩小提示文字，更紧凑 */
        @media (max-width: 768px) {
            font-size: 9px !important;
            top: -0.8vh !important;
        }
    }
}

/* 登录按钮项：增加顶部间距，实现按钮下调（核心修改） */
.login-btn-item {
    margin-top: 2vh !important; /* 从0.4vh增大到2vh，按钮整体下调（可按需调整数值） */
    margin-bottom: 1vh !important;
}

/* 验证码栏还原原有样式，仅修改输入框 */
.verify-code {
    display: flex;
    gap: 12px; /* 还原原有间距，不再缩小 */
    align-items: center; /* 保持垂直居中，避免错位 */

    /* 仅缩短验证码输入框，不修改其他样式 */
    .verify-input {
        flex: none !important; /* 取消弹性拉伸，固定宽度 */
        width: 150px !important; /* 直接设置固定宽度，缩短输入框（可根据需要调整数值） */
        height: 36px; /* 保持与原有输入框高度一致 */
    }

    /* 验证码图片容器还原原有样式，不额外修改 */
    .code-img {
        flex-shrink: 0; /* 禁止缩小，避免被挤压 */
        width: 80px;
        height: 36px;
    }
}

/* 登录按钮：适当缩小高度和字体，保持紧凑 */
.login-btn {
    width: 100%;
    height: 36px; /* 进一步缩小按钮高度，从40px→36px */
    font-size: 0.8vw; /* 缩小按钮文字大小，从0.9vw→0.8vw */
    margin-top: 0; /* 移除额外间距，靠form-item间距控制 */
    border-radius: 18px; /* 匹配按钮高度，保持圆角比例 */
    transition: all 0.3s ease;
    @media (max-width: 768px) {
        font-size: 13px; /* 移动端按钮文字适配 */
        height: 25px; /* 移动端进一步缩小 */
        border-radius: 17px;
    }

    &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 15px rgba(0, 0, 0, 0.1);
    }
}

/* 登录底部：增加顶部间距，实现底部内容下调（核心修改） */
.login-footer {
    display: flex;
    justify-content: space-between;
    margin: 2vh 0 0 !important; /* 从1vh增大到2vh，底部内容整体下调（可按需调整数值） */
    color: #666;
    font-size: 0.65vw; /* 进一步缩小字体，从0.7vw→0.65vw */
    @media (max-width: 768px) {
        font-size: 10px; /* 移动端底部文字适配，从11px→10px */
    }

    .link {
        color: var(--primary-color);
        text-decoration: none;
        transition: color 0.3s ease;

        &:hover {
            color: var(--primary-color-light);
        }
    }
    .register-link {
        span {
            margin-right: 0.5vw; /* 缩小文字与链接的间距 */
        }
    }
}

/* 动画相关样式 - 保留原有动画效果 */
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