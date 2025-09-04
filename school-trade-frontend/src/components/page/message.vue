<template>
    <div class="message-wrapper">
        <app-head></app-head>
        <app-body>
            <div class="message-container">
                <div class="message-header">
                    <h2>我的消息</h2>
                    <span class="message-count">共 {{ meslist.length }} 条</span>
                </div>
                
                <div v-if="meslist.length === 0" class="empty-message">
                    <div class="empty-content">
                        <i class="el-icon-chat-line-round"></i>
                        <p>暂无消息</p>
                    </div>
                </div>
                
                <div v-for="(mes,index) in meslist" 
                     class="message-item" 
                     @click="toDetails(mes.idle.id)"
                     :class="{'active-item': activeIndex === index}"
                     @mouseenter="activeIndex = index"
                     @mouseleave="activeIndex = -1">
                    <div class="message-avatar">
                        <el-image
                            style="width: 55px; height: 55px; border-radius: 50%;"
                            :src="mes.fromU.avatar"
                            fit="cover">
                            <div slot="error" class="avatar-error">
                                <i class="el-icon-user-solid"></i>
                            </div>
                        </el-image>
                    </div>
                    
                    <div class="message-content">
                        <div class="message-top">
                            <span class="nickname">{{ mes.fromU.nickname }}</span>
                            <span class="time">{{ formatTime(mes.createTime) }}</span>
                        </div>
                        <p class="message-text">{{ mes.content }}</p>
                        <div class="idle-info">
                            <span class="idle-title">相关闲置: {{ mes.idle.idleName || '未命名' }}</span>
                        </div>
                    </div>
                    
                    <div class="message-preview">
                        <el-image
                            style="width: 80px; height: 80px; border-radius: 4px;"
                            :src="mes.idle.imgUrl"
                            fit="cover">
                            <div slot="error" class="image-error">
                                <i class="el-icon-picture-outline"></i>
                            </div>
                        </el-image>
                    </div>
                </div>
            </div>
            <app-foot></app-foot>
        </app-body>
    </div>
</template>

<script>
    import AppHead from '../common/AppHeader.vue';
    import AppBody from '../common/AppPageBody.vue';
    import AppFoot from '../common/AppFoot.vue';

    export default {
        name: "Message",
        components: {
            AppHead,
            AppBody,
            AppFoot
        },
        data() {
            return {
                meslist: [],
                activeIndex: -1
            };
        },
        created() {
            this.loadMessages();
        },
        methods: {
            loadMessages() {
                this.$api.getAllMyMessage().then(res => {
                    if(res.status_code === 1) {
                        this.processMessages(res.data);
                    }
                });
            },
            processMessages(data) {
                this.meslist = data.map(item => {
                    let imgList = item.idle.pictureList ? JSON.parse(item.idle.pictureList) : [];
                    return {
                        ...item,
                        idle: {
                            ...item.idle,
                            imgUrl: imgList.length ? imgList[0] : '',
                            idleName: item.idle.idleName || '未命名闲置'
                        },
                        content: item.content.replace(/<br>/g, ' ')
                    };
                });
            },
            toDetails(id) {
                this.$router.push({ path: '/details', query: { id: id } });
            },
            formatTime(time) {
                if (!time) return '';
                const date = new Date(time);
                return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
            }
        }
    }
</script>

<style scoped>
    .message-wrapper {
        background-color: #f5f7fa;
        min-height: 100vh;
    }
    
    .message-container {
        max-width: 900px;
        margin: 0 auto;
        padding: 20px;
        background: #fff;
        border-radius: 8px;
        box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    }
    
    .message-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-bottom: 15px;
        border-bottom: 1px solid #ebeef5;
        margin-bottom: 15px;
    }
    
    .message-header h2 {
        font-size: 20px;
        color: #303133;
        margin: 0;
    }
    
    .message-count {
        font-size: 14px;
        color: #909399;
    }
    
    .empty-message {
        padding: 50px 0;
        text-align: center;
    }
    
    .empty-content {
        display: inline-flex;
        flex-direction: column;
        align-items: center;
        color: #c0c4cc;
    }
    
    .empty-content i {
        font-size: 50px;
        margin-bottom: 10px;
    }
    
    .message-item {
        display: flex;
        padding: 15px;
        margin-bottom: 10px;
        border-radius: 6px;
        background: #fff;
        cursor: pointer;
        transition: all 0.2s;
        border: 1px solid #ebeef5;
    }
    
    .message-item:hover, .active-item {
        background-color: #f5f9ff;
        border-color: #d9ecff;
    }
    
    .message-avatar {
        margin-right: 15px;
    }
    
    .avatar-error {
        width: 100%;
        height: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        background: #f5f7fa;
        color: #c0c4cc;
        font-size: 20px;
        border-radius: 50%;
    }
    
    .message-content {
        flex: 1;
        min-width: 0;
    }
    
    .message-top {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;
    }
    
    .nickname {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
    
    .time {
        font-size: 12px;
        color: #909399;
        margin-left: 10px;
        white-space: nowrap;
    }
    
    .message-text {
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
        line-height: 1.5;
        word-break: break-all;
    }
    
    .idle-info {
        font-size: 13px;
        color: #909399;
    }
    
    .idle-title {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
    
    .message-preview {
        margin-left: 15px;
        flex-shrink: 0;
    }
    
    .image-error {
        width: 100%;
        height: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        background: #f5f7fa;
        color: #c0c4cc;
        font-size: 20px;
    }
    
    @media (max-width: 768px) {
        .message-container {
            padding: 15px;
        }
        
        .message-item {
            flex-direction: column;
        }
        
        .message-avatar {
            margin-right: 0;
            margin-bottom: 10px;
        }
        
        .message-preview {
            margin-left: 0;
            margin-top: 10px;
        }
    }
</style>