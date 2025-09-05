<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div class="release-idle-container">
                <div class="release-idle-container-title">发布二手物品</div>
                <div class="release-idle-container-form">
                    <el-card shadow="hover" class="form-card">
                        <el-input 
                            placeholder="请输入二手物品名称" 
                            v-model="idleItemInfo.idleName"
                            maxlength="30"
                            show-word-limit
                            class="input-item">
                        </el-input>
                        
                        <el-input
                            class="release-idle-detiles-text input-item"
                            type="textarea"
                            :autosize="{ minRows: 4, maxRows: 8 }"
                            placeholder="请输入物品的详细介绍..."
                            v-model="idleItemInfo.idleDetails"
                            maxlength="1000"
                            show-word-limit>
                        </el-input>
                        
                        <div class="release-idle-place input-item">
                            <div class="release-tip">您的地区</div>
                            <el-cascader
                                :options="options"
                                v-model="selectedOptions"
                                @change="handleChange"
                                :separator="' '"
                                placeholder="请选择地区"
                                clearable>
                            </el-cascader>
                        </div>
                        
                        <div class="flex-row input-item">
                            <div class="category-selector">
                                <div class="release-tip">物品类别</div>
                                <el-select 
                                    v-model="idleItemInfo.idleLabel" 
                                    placeholder="请选择类别"
                                    style="width: 100%">
                                    <el-option
                                        v-for="item in options2"
                                        :key="item.value"
                                        :label="item.label"
                                        :value="item.value">
                                    </el-option>
                                </el-select>
                            </div>
                            
                            <div class="price-input">
                                <div class="release-tip">物品价格</div>
                                <el-input-number 
                                    v-model="idleItemInfo.idlePrice" 
                                    :precision="2" 
                                    :step="10" 
                                    :max="10000000"
                                    :min="0"
                                    controls-position="right"
                                    style="width: 100%">
                                    <template slot="prepend">¥</template>
                                </el-input-number>
                            </div>
                        </div>
                        
                        <div class="release-idle-container-picture input-item">
                            <div class="release-idle-container-picture-title">上传物品照片 (最多10张)</div>
                            <el-upload
                                action="http://localhost:8080/file/"
                                :on-preview="fileHandlePreview"
                                :on-remove="fileHandleRemove"
                                :on-success="fileHandleSuccess"
                                :show-file-list="showFileList"
                                :limit="10"
                                :on-exceed="handleExceed"
                                accept="image/*"
                                drag
                                multiple
                                class="uploader">
                                <i class="el-icon-upload"></i>
                                <div class="el-upload__text">将图片拖到此处，或<em>点击上传</em></div>
                                <div class="el-upload__tip" slot="tip">支持jpg/png格式，单张不超过5MB</div>
                            </el-upload>
                            
                            <div class="picture-list" v-if="imgList.length > 0">
                                <div class="picture-grid">
                                    <el-image 
                                        style="width: 120px; height: 120px; margin: 5px;" 
                                        fit="cover"
                                        v-for="(img,index) in imgList" 
                                        :src="img"
                                        :key="index"
                                        :preview-src-list="imgList">
                                        <div slot="error" class="image-slot">
                                            <i class="el-icon-picture-outline"></i>
                                        </div>
                                    </el-image>
                                </div>
                            </div>
                            
                            <el-dialog :visible.sync="imgDialogVisible" title="图片预览">
                                <img width="100%" :src="dialogImageUrl" alt="">
                            </el-dialog>
                        </div>
                        
                        <div class="submit-button">
                            <el-button 
                                type="primary" 
                                @click="releaseButton"
                                :disabled="!isFormValid"
                                round
                                size="medium">
                                确认发布
                            </el-button>
                        </div>
                    </el-card>
                </div>
            </div>
            <app-foot></app-foot>
        </app-body>
    </div>
</template>

<script>
    import AppHead from '../common/AppHeader.vue';
    import AppBody from '../common/AppPageBody.vue'
    import AppFoot from '../common/AppFoot.vue'
    import options from '../common/country-data.js'

    export default {
        name: "release",
        components: {
            AppHead,
            AppBody,
            AppFoot
        },
        data() {
            return {
                imgDialogVisible: false,
                dialogImageUrl: '',
                showFileList: true,
                options: options,
                selectedOptions: [],
                options2: [
                    { value: 1, label: '数码' },
                    { value: 2, label: '家电' },
                    { value: 3, label: '户外' },
                    { value: 4, label: '图书' },
                    { value: 5, label: '其他' }
                ],
                imgList: [],
                idleItemInfo: {
                    idleName: '',
                    idleDetails: '',
                    pictureList: '',
                    idlePrice: 0,
                    idlePlace: '',
                    idleLabel: ''
                }
            };
        },
        computed: {
            isFormValid() {
                return this.idleItemInfo.idleName &&
                    this.idleItemInfo.idleDetails &&
                    this.idleItemInfo.idlePlace &&
                    this.idleItemInfo.idleLabel &&
                    this.idleItemInfo.idlePrice >= 0 &&
                    this.imgList.length > 0;
            }
        },
        methods: {
            handleChange(value) {
                this.idleItemInfo.idlePlace = value[1];
            },
            fileHandleRemove(file, fileList) {
                for(let i = 0; i < this.imgList.length; i++) {
                    if(this.imgList[i] === file.response.data) {
                        this.imgList.splice(i, 1);
                    }
                }
            },
            fileHandlePreview(file) {
                this.dialogImageUrl = file.response.data;
                this.imgDialogVisible = true;
            },
            fileHandleSuccess(response, file, fileList) {
                this.imgList.push(response.data);
            },
            releaseButton() {
                this.idleItemInfo.pictureList = JSON.stringify(this.imgList);
                
                this.$api.addIdleItem(this.idleItemInfo).then(res => {
                    if (res.status_code === 1) {
                        this.$message({
                            message: '发布成功！',
                            type: 'success',
                            duration: 1500,
                            showClose: true
                        });
                        this.$router.replace({ path: '/details', query: { id: res.data.id } });
                    } else {
                        this.$message.error('发布失败！' + res.msg);
                    }
                }).catch(e => {
                    this.$message.error('请填写完整信息');
                });
            },
            handleExceed(files, fileList) {
                this.$message.warning(`最多上传10张图片，您已上传${fileList.length}张`);
            }
        }
    }
</script>

<style scoped>

    ::v-deep .el-input .el-input__count {
        color: #bbb !important;
        background-color: transparent !important;
    }

    ::v-deep .el-textarea .el-input__count-inner {
        color: #bbb !important;
        background-color: transparent !important;
    }
    
    ::v-deep .el-textarea .el-input__count {
        color: #bbb !important;
        background-color: transparent !important;
    }
    
    .release-idle-container {
        min-height: 85vh;
        background-color: #1a1a1a;
        padding: 20px 0;
    }

    .release-idle-container-title {
        font-size: 24px;
        padding: 20px 0;
        font-weight: 600;
        color: #e0e0e0;
        width: 100%;
        text-align: center;
        letter-spacing: 1px;
    }

    .release-idle-container-form {
        max-width: 800px;
        margin: 0 auto;
        padding: 0 20px;
    }

    .form-card {
        border-radius: 8px;
        padding: 20px;
        background-color: #2d2d2d;
        border: 1px solid #3a3a3a;
        color: #e0e0e0;
    }

    .input-item {
        margin-bottom: 20px;
    }

    .release-idle-detiles-text {
        width: 100%;
    }

    .release-idle-place {
        display: flex;
        align-items: center;
        flex-direction: column;
        align-items: flex-start;
    }

    .release-tip {
        color: #bbb;
        margin-bottom: 8px;
        font-size: 14px;
        display: block;
    }

    .flex-row {
        display: flex;
        justify-content: space-between;
        gap: 20px;
    }

    .category-selector, .price-input {
        flex: 1;
    }

    .release-idle-container-picture {
        margin: 25px 0;
    }

    .release-idle-container-picture-title {
        margin: 10px 0;
        color: #bbb;
        font-size: 14px;
    }

    .uploader {
        border: 1px dashed #444;
        border-radius: 6px;
        padding: 20px;
        background-color: #222;
        transition: border-color 0.3s;
        color: #e0e0e0;
    }

    .uploader:hover {
        border-color: #409EFF;
    }

    .el-upload__text {
        color: #ccc;
    }

    .el-upload__text em {
        color: #409EFF;
    }

    .el-upload__tip {
        font-size: 12px;
        color: #909399;
        margin-top: 10px;
    }

    .picture-list {
        margin: 20px 0;
    }

    .picture-grid {
        display: flex;
        flex-wrap: wrap;
        justify-content: flex-start;
    }

    .submit-button {
        display: flex;
        justify-content: center;
        margin: 30px 0 20px;
    }

    .el-button {
        width: 200px;
        height: 40px;
        font-size: 16px;
    }

    /* 深色主题的 Element UI 组件样式 */
    ::v-deep .el-input__inner {
        background-color: #3a3a3a;
        border: 1px solid #444;
        color: #e0e0e0;
    }

    ::v-deep .el-input__inner:focus {
        border-color: #409EFF;
    }

    ::v-deep .el-textarea__inner {
        background-color: #3a3a3a;
        border: 1px solid #444;
        color: #e0e0e0;
    }

    ::v-deep .el-textarea__inner:focus {
        border-color: #409EFF;
    }

    ::v-deep .el-cascader .el-input .el-input__inner {
        background-color: #3a3a3a;
        border: 1px solid #444;
        color: #e0e0e0;
    }

    ::v-deep .el-select .el-input .el-input__inner {
        background-color: #3a3a3a;
        border: 1px solid #444;
        color: #e0e0e0;
    }

    ::v-deep .el-input-number {
        background-color: #3a3a3a;
    }

    ::v-deep .el-input-number__decrease,
    ::v-deep .el-input-number__increase {
        background-color: #333;
        color: #e0e0e0;
        border-left: 1px solid #444;
    }

    ::v-deep .el-input-number__decrease:hover,
    ::v-deep .el-input-number__increase:hover {
        background-color: #444;
        color: #409EFF;
    }

    ::v-deep .el-input-group__prepend {
        background-color: #333;
        border: 1px solid #444;
        color: #e0e0e0;
        border-right: none;
    }

    ::v-deep .el-input-number .el-input__inner {
        background-color: transparent;
        border: none;
    }

    ::v-deep .el-card {
        background-color: #2d2d2d;
        border: 1px solid #3a3a3a;
        color: #e0e0e0;
    }

    ::v-deep .el-card__body {
        color: #e0e0e0;
    }

    ::v-deep .el-upload-dragger {
        background-color: #222;
        border: 1px dashed #444;
    }

    ::v-deep .el-upload-dragger:hover {
        border-color: #409EFF;
    }

    ::v-deep .el-dialog {
        background-color: #2d2d2d;
    }

    ::v-deep .el-dialog__title {
        color: #e0e0e0;
    }

    ::v-deep .el-dialog__body {
        color: #e0e0e0;
        padding: 20px;
    }

    ::v-deep .el-dialog__header {
        border-bottom: 1px solid #3a3a3a;
    }

    ::v-deep .el-dialog__headerbtn .el-dialog__close {
        color: #909399;
    }

    ::v-deep .el-dialog__headerbtn .el-dialog__close:hover {
        color: #409EFF;
    }

    @media (max-width: 768px) {
        .release-idle-container-form {
            padding: 0 15px;
        }
        
        .flex-row {
            flex-direction: column;
        }
        
        .category-selector, .price-input {
            width: 100%;
            margin-bottom: 15px;
        }
    }
</style>