<template>
    <div class="welcome-container">
        <!-- 仅保留欢迎文字 -->
        <div class="welcome-text">欢迎登录非遗文化分享平台后台</div>
    </div>
</template>

<script>
export default {
    name: 'Home',
    props: {},
    data() {
        return {};
    },
    created() {},
    mounted() {},
    methods: {}
}       
</script>

<style scoped>
/* 容器样式，确保文字居中展示 */
.welcome-container {
    width: 100%;
    height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    background-color: #f5f7fa; /* 与后台整体风格统一的背景色 */
}

/* 欢迎文字样式，美观醒目 */
.welcome-text {
    font-size: 28px; /* 字体大小适中 */
    font-weight: bold; /* 加粗突出 */
    color: #96292A; /* 延续后台主题色，保持风格一致 */
    letter-spacing: 2px; /* 字间距提升可读性 */
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); /* 轻微阴影增强层次感 */
}

/* 响应式适配，移动端显示更友好 */
@media (max-width: 768px) {
    .welcome-text {
        font-size: 20px; /* 移动端缩小字体 */
        text-align: center;
        padding: 0 20px;
    }
}
</style>