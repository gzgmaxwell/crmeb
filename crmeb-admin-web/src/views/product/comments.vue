<template>
  <div class="divBox">
    <el-form inline label-position="right" style="text-align: right">
      <el-form-item label="评论数量:">
        <el-input-number v-model="tableFrom.createNum" controls-position="right" :min="1" :max="10"></el-input-number>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="small" @click="generate">批量生成</el-button>
        <!-- <el-button type="primary" size="small" @click="commit" :disabled="!tableData.length">保存</el-button> -->
      </el-form-item>
    </el-form>
    <el-table :data="tableData">
      <el-table-column type="index" width="60" label="序号" align="center" />
      <el-table-column prop="nickname" label="用户" align="center"> </el-table-column>
      <el-table-column prop="comment" label="评论" :show-overflow-tooltip="true" align="center"> </el-table-column>
      <el-table-column label="操作" width="70px" align="center">
        <template slot-scope="scope">
          <template>
            <a @click="onEdit(scope.row)">修改</a>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin: 20px 0px; text-align: right">
      <el-pagination
        background
        :page-sizes="[10, 20, 40, 60, 80]"
        :page-size="tableFrom.limit"
        :current-page="tableFrom.page"
        layout="total, sizes, prev, pager, next, jumper"
        :total="tableFrom.total"
        @size-change="handleSizeChange"
        @current-change="pageChange"
      />
    </div>
    <el-dialog
      title="修改评论"
      :visible.sync="editCommentsVisible"
      width="30%"
      center
      v-if="editCommentsVisible"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-input type="textarea" v-model="comments.comment" placeholder="请输入评论内容"></el-input>
      <div slot="footer" class="dialog-footer">
        <el-button @click="editCommentsVisible = false">取 消</el-button>
        <el-button type="primary" @click="editCommit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { productCommentListApi, productReplyCreateBatch, productReplayEdit } from '@/api/product';
export default {
  props: {
    commentsId: {
      type: Number,
      default: '',
    },
  },

  data() {
    return {
      comments: {
        comment: '',
      },
      editCommentsVisible: false,
      tableFrom: {
        productId: this.commentsId,
        page: 1,
        limit: 10,
        total: 0,
        createNum: 1,
      },
      tableData: [],
    };
  },
  mounted() {
    this.getList();
  },
  methods: {
    getList() {
      productCommentListApi(this.tableFrom).then((res) => {
        this.tableData = res.list;
        this.tableFrom.total = res.total;
      });
    },
    generate() {
      productReplyCreateBatch({ createNum: this.tableFrom.createNum, productId: this.commentsId })
        .then((res) => {
          if (res.length) {
            this.getList();
            this.$message.success('生成成功');
          }
        })
        .catch(() => {});
    },
    editCommit() {
      if (this.comments.comment == '') {
        return this.$message.warning('请输入评论内容');
      }
      productReplayEdit(this.comments).then((res) => {
        this.$message.success('修改成功');
        this.getList();
        this.editCommentsVisible = false;
      });
    },
    onEdit(row) {
      this.editCommentsVisible = true;
      this.comments = {
        id: row.id,
        comment: row.comment,
      };
    },
    handleSizeChange(val) {
      this.tableFrom.limit = val;
      this.getList();
    },
    pageChange(val) {
      this.tableFrom.page = val;
      this.getList();
    },
  },
};
</script>

<style lang="sass" scoped></style>
