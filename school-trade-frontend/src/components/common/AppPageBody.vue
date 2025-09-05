<template>
    <div class="main-container">
        <div class="main-content">
            <slot></slot>
        </div>
    </div>
</template>

<script>
    export default {
        name: "PageBody"
    }
</script>

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
        }
        
        body {
            background-color: #f5f7fa;
            padding-top: 80px;
        }
        
        /* 页面主体布局优化 */
        .main-container {
            background-color: #333232;
            margin-top: 35px;
            display: flex;
            justify-content: center;
            padding: 0 20px;
            width: 100%;
        }
        
        .main-content {
            width: 70%;
            background-color: #1f1e1eb4;
            min-height: 100vh;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
            padding: 30px;
            transition: all 0.3s ease;
        }
        
        .main-content:hover {
            box-shadow: 0 6px 25px rgba(0, 0, 0, 0.09);
        }
        
        /* 响应式设计 */
        @media (max-width: 1100px) {
            .main-content {
                width: 100%;
            }
        }
        
        @media (max-width: 768px) {
            .main-container {
                margin-top: 80px;
                padding: 0 15px;
            }
            
            .main-content {
                padding: 20px 15px;
                border-radius: 8px;
            }
        }
    </style>