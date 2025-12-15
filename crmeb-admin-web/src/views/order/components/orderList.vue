<template>
  <div class="divBox">
    <el-form size="small" inline label-position="right" @submit.native.prevent>
      <el-form-item label-width="66px">
        <el-input
          v-model.trim="tableFrom.payPrice"
          placeholder="查询商品金额"
          class="selWidth"
          size="small"
          clearable
          @keyup.enter.native="handleSearchList"
        />
      </el-form-item>
      <el-form-item label-width="66px">
        <el-input
          v-model.trim="tableFrom.uid"
          placeholder="查询登录账号"
          class="selWidth"
          size="small"
          clearable
          @keyup.enter.native="handleSearchList"
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" size="small" @click="handleSearchList">查询</el-button>
        <el-button size="small" @click="handleReset">重置</el-button>
      </el-form-item>
      <el-button type="primary" size="small" @click="dowlod">模版下载</el-button>
      <el-upload
        class="upload-demo"
        style="display: inline-block"
        action=""
        :auto-upload="true"
        :show-file-list="false"
        :http-request="upload"
        :before-upload="beforeUploadFile"
      >
        <el-button type="success">导入</el-button>
      </el-upload>
    </el-form>
    <!-- 自定义上传列表及进度条 -->
    <ul class="upload-progress" v-if="file">
      <li>
        <span>{{ file.name }}</span>
        <button class="el-icon-close" @click="handleFileRemove()" :disabled="cancels"></button>
        <el-progress v-if="showProgress" :stroke-width="5" :percentage="progress" />
      </li>
    </ul>
    <el-table v-loading="listLoading" :data="tableData.data" size="small" highlight-current-row class="mt20">
      <el-table-column label="序号" align="center" type="index" width="60" />
      <el-table-column label="订单编号" min-width="220" prop="orderNo" align="center" />
      <el-table-column prop="uid" label="登录账号" min-width="150" align="center" />
      <el-table-column prop="payPrice" label="金额" min-width="80" align="center" />
      <el-table-column
        prop="productName"
        label="商品名称"
        min-width="140"
        align="center"
        :show-overflow-tooltip="true"
      />
      <el-table-column prop="createTime" label="时间" min-width="140" align="center" />
      <el-table-column width="140" fixed="right" align="center" label="操作">
        <template slot-scope="scope">
          <a @click="edit(scope.row)"> 编辑</a>
          <el-divider direction="vertical"></el-divider>
          <a @click="dialogueList(scope.row)"> 对话列表</a>
        </template>
      </el-table-column>
    </el-table>
    <div class="block">
      <el-pagination
        background
        :page-sizes="[10, 20, 40, 60, 80]"
        :page-size="tableFrom.limit"
        :current-page="tableFrom.page"
        layout="total, sizes, prev, pager, next, jumper"
        :total="tableData.total"
        @size-change="handleSizeChange"
        @current-change="pageChange"
      />
    </div>
    <el-dialog
      title="编辑订单金额"
      :visible.sync="orderVisible"
      width="40%"
      v-if="orderVisible"
      :close-on-click-modal="false"
    >
      <editOrder :row="row" />
    </el-dialog>
    <el-dialog
      title="对话列表"
      :visible.sync="dialogueVisible"
      width="35%"
      v-if="dialogueVisible"
      :close-on-click-modal="false"
    >
      <dialogueList :row="row" />
    </el-dialog>
  </div>
</template>
<script>
import { orderListApi, orderTempDownload, orderImportOrder } from '@/api/order';
import editOrder from './editOrder.vue';
import dialogueList from './dialogueList.vue';
export default {
  name: 'orderList',
  components: {
    editOrder,
    dialogueList,
  },
  props: {
    orderType: {
      type: String,
      default: '',
      required: true,
    },
  },
  data() {
    return {
      dialogueVisible: false,
      orderVisible: false,
      row: {},
      // 文件删除按钮禁用状态
      cancels: false,
      // 是否显示进度条
      showProgress: false,
      // 上传进度
      progress: 0,
      file: null,
      tableData: {
        data: [],
        total: 0,
      },
      listLoading: true,
      tableFrom: {
        platformType: this.orderType,
        uid: '',
        payPrice: '',
        page: 1,
        limit: 10,
      },
    };
  },
  mounted() {
    this.getList();
  },
  methods: {
    // 上传文件之前
    beforeUploadFile(file) {
      let extension = file.name.substring(file.name.lastIndexOf('.') + 1);
      if (extension !== 'xlsx') {
        this.$message.warning('只能上传后缀是.xlsx');
        return false;
      }
    },
    //上传
    async upload(param) {
      this.cancels = true;
      this.file = param.file;
      const formData = new FormData();
      formData.append('file', param.file);
      this.progress = 0;
      this.showProgress = true;
      try {
        await orderImportOrder(formData, (progress) => {
          this.progress = progress;
        });
        this.showProgress = false;
        this.file = '';
        this.cancels = false;
        this.getList();
        this.$message.success('上传成功');
      } catch (error) {
        this.$message.error('上传失败');
        this.showProgress = false;
        this.cancels = false;
      }
    },
    // 上传文件移除
    handleFileRemove() {
      this.file = '';
    },
    //模版下载
    async dowlod() {
      let res = await orderTempDownload();
      window.location.href = res.fileName;
    },
    //编辑
    edit(row) {
      this.orderVisible = true;
      this.row = {
        ...row,
        platformType: this.orderType,
        callback: (data) => {
          if (data) {
            this.getList();
          }
          this.orderVisible = false;
        },
      };
    },
    //对话列表编辑
    dialogueList(row) {
      this.dialogueVisible = true;
      this.row = {
        ...row,
        platformType: this.orderType,
        callback: (data) => {
          if (data) {
            this.getList();
          }
          this.dialogueVisible = false;
        },
      };
    },
    handleReset() {
      this.tableFrom.uid = '';
      this.tableFrom.payPrice = '';
      this.handleSearchList();
    },
    handleSearchList() {
      this.tableFrom.page = 1;
      this.getList();
    },
    // 列表
    getList() {
      this.listLoading = true;
      orderListApi(this.tableFrom)
        .then((res) => {
          this.tableData.data = res.list || [];
          this.tableData.total = res.total;
          this.listLoading = false;
        })
        .catch(() => {
          this.listLoading = false;
        });
    },
    pageChange(page) {
      this.tableFrom.page = page;
      this.getList();
    },
    handleSizeChange(val) {
      this.tableFrom.limit = val;
      this.getList();
    },
  },
};
</script>

<style lang="scss" scoped>
.upload-progress {
  list-style: none;
  padding: 0;
  li {
    position: relative;
    border: 1px solid #ccc;
    border-radius: 5px;
    padding: 15px 10px;
    margin-top: 5px;
    .el-icon-close {
      border: none;
      outline: none;
      background: none;
      display: block;
      position: absolute;
      top: 5px;
      right: 5px;
      cursor: pointer;
      opacity: 0.75;
      color: #606266;
    }
  }
}
</style>
