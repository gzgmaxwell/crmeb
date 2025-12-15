<template>
  <div class="divBox relative">
    <el-card
      :bordered="false"
      shadow="never"
      class="ivu-mt"
      :body-style="{ padding: 0 }"
      v-hasPermi="['platform:product:page:list']"
    >
      <div class="padding-add">
        <el-form inline label-position="right" @submit.native.prevent>
          <el-form-item label="商品搜索：">
            <el-input
              v-model="keywords"
              placeholder="请输入商品名称，关键字"
              class="selWidth"
              size="small"
              clearable
              @keyup.enter.native="handleSeachList"
            ></el-input>
          </el-form-item>
          <el-form-item label="商品分类：">
            <el-cascader
              ref="cascader"
              v-model="tableFrom.categoryId"
              @change="handleSeachList"
              clearable
              :options="adminProductClassify"
              :props="categoryProps"
              size="small"
              class="selWidth"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="small" @click="handleSeachList" v-hasPermi="['platform:product:page:list']"
              >查询</el-button
            >
            <el-button size="small" @click="reset">重置</el-button>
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
          <el-button size="small" type="primary" @click="onAdd" v-hasPermi="['platform:product:brand:add']">
            添加</el-button
          >
        </el-form>
      </div>
    </el-card>
    <!-- 自定义上传列表及进度条 -->
    <ul class="upload-progress" v-if="file">
      <li>
        <span>{{ file.name }}</span>
        <button class="el-icon-close" @click="handleFileRemove()" :disabled="cancels"></button>
        <el-progress v-if="showProgress" :stroke-width="5" :percentage="progress" />
      </li>
    </ul>
    <el-card class="box-card mt14" :body-style="{ padding: '0 20px 20px' }" shadow="never" :bordered="false">
      <el-table
        v-loading="listLoading"
        :data="tableData.data"
        style="width: 100%"
        class="mt20 tableSelection"
        size="small"
        :highlight-current-row="true"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="index" width="60" label="序号" align="center" />
        <el-table-column prop="primaryCategoryName" width="80" label="一级分类" align="center" />
        <el-table-column prop="secondaryCategoryName" width="80" label="二级分类" align="center" />
        <el-table-column prop="tertiaryCategoryName" width="80" label="三级分类" align="center" />
        <el-table-column label="商品名称" prop="name" min-width="180" :show-overflow-tooltip="true" align="center">
        </el-table-column>
        <el-table-column label="商品图" width="80">
          <template slot-scope="scope">
            <div class="demo-image__preview line-heightOne">
              <el-image :src="scope.row.image" :preview-src-list="[scope.row.image]" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" min-width="100" align="center" />
        <el-table-column label="购买价" prop="cost" min-width="100"> </el-table-column>
        <el-table-column label="出售价" prop="price" min-width="100"> </el-table-column>
        <el-table-column label="操作" width="150px" fixed="right" align="center">
          <template slot-scope="scope">
            <template>
              <a @click="onEdit(scope.row)">编辑</a>
              <el-divider direction="vertical"></el-divider>
              <a @click="handleDelete(scope.row.id)">删除</a>
              <el-divider direction="vertical"></el-divider>
              <a @click="comments(scope.row.id)">评论</a>
            </template>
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
    </el-card>
    <creat-band ref="creatBands" :editData="editData" @getList="getList" />
    <el-dialog
      title="评论"
      :visible.sync="commentsVisible"
      width="50%"
      v-if="commentsVisible"
      :close-on-click-modal="false"
    >
      <comments :commentsId="commentsId" />
    </el-dialog>
  </div>
</template>

<script>
import { productLstApi, proDelete, updateProductApi, productImport, productTemplateApi } from '@/api/product';
import { mapGetters } from 'vuex';
import { handleDeleteTable } from '@/libs/public';
import creatBand from './creatBand';
import comments from './comments';
export default {
  name: 'ProductList',
  components: { creatBand, comments },
  data() {
    return {
      commentsVisible: false,
      commentsId: '',
      // 文件删除按钮禁用状态
      cancels: false,
      // 是否显示进度条
      showProgress: false,
      // 上传进度
      progress: 0,
      file: null,
      editData: {},
      categoryProps: {
        value: 'id',
        label: 'name',
        children: 'childList',
        expandTrigger: 'hover',
        checkStrictly: false,
        emitPath: false,
        multiple: false,
      },
      listLoading: false,
      tableData: {
        data: [],
        total: 0,
      },
      tableFrom: {
        page: 1,
        limit: 10,
        categoryId: null,
        keywords: '',
        type: '1',
        isSelf: null,
        merId: null,
        isPaidMember: null,
        productType: null,
      },
      keywords: '',
      dialogVisible: false,
      loading: false,
    };
  },
  mounted() {
    this.getList();
    if (!localStorage.getItem('adminProductClassify')) this.$store.dispatch('product/getAdminProductClassify');
  },
  computed: {
    ...mapGetters(['adminProductClassify', 'frontDomain']),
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
        await productImport(formData, (progress) => {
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

    //搜索
    handleSeachList() {
      this.getList(1);
    },
    handleClose() {
      this.dialogVisible = false;
    },

    handleSelectionChange(val) {},
    submit(formValue, id) {
      const data = {
        id: id,
        ficti: formValue.ficti,
        rank: formValue.rank,
      };
      updateProductApi(data)
        .then((res) => {
          this.$message.success('操作成功');
          this.$msgbox.close();
          this.getList(1);
        })
        .catch(() => {
          this.loading = false;
        });
    },
    // 列表
    getList(num) {
      this.tableFrom.page = num ? num : this.tableFrom.page;
      this.tableFrom.keywords = encodeURIComponent(this.keywords);
      this.listLoading = true;
      productLstApi(this.tableFrom)
        .then((res) => {
          this.tableData.data = res.list;
          this.tableData.total = res.total;
          this.listLoading = false;
        })
        .catch((res) => {
          this.listLoading = false;
          this.$message.error(res.message);
        });
    },
    reset() {
      this.keywords = '';
      this.tableFrom.categoryId = null;
      this.tableFrom.keywords = null;
      this.tableFrom.isSelf = null;
      this.tableFrom.merId = null;
      this.tableFrom.isPaidMember = null;
      this.tableFrom.productType = null;
      this.getList(1);
    },
    pageChange(page) {
      this.tableFrom.page = page;
      this.getList();
    },
    handleSizeChange(val) {
      this.tableFrom.limit = val;
      this.getList();
    },
    //模版下载
    async dowlod() {
      let res = await productTemplateApi();
      window.location.href = res.fileName;
    },
    // 添加
    onAdd() {
      this.editData = {};
      this.$refs.creatBands.dialogVisible = true;
    },
    // 编辑
    onEdit(row) {
      this.editData = row;
      this.$refs.creatBands.dialogVisible = true;
    },
    // 删除
    handleDelete(id) {
      this.$modalSure(`确定要删除商品吗?`)
        .then(() => {
          proDelete(id).then(() => {
            this.$message.success('删除成功');
            handleDeleteTable(this.tableData.data.length, this.tableFrom);
            this.getList();
          });
        })
        .catch(() => {});
    },
    //评论
    comments(id) {
      this.commentsId = id;
      this.commentsVisible = true;
    },
  },
};
</script>

<style scoped lang="scss">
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
.relative {
  position: relative;
}
</style>
