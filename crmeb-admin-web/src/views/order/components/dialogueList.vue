<template>
  <el-form :model="ruleForm" :rules="rules" ref="ruleForm" class="demo-ruleForm" label-width="50px">
    <template>
      <div>
        <div v-for="(item, index) in ruleForm.list" :key="item.id">
          <el-form-item label="问题:">
            <el-input v-model="item.question" style="width: 500px" placeholder="请输入问题"> </el-input>
            <i
              class="el-icon-remove btn"
              @click.prevent="removeProps(item.id)"
              v-if="index > 0 || ruleForm.list.length > 1"
            ></i>
            <i
              class="el-icon-circle-plus btn"
              @click="addProps"
              v-if="index >= 0 && index === ruleForm.list.length - 1"
            ></i>
          </el-form-item>
          <el-form-item label="回答:">
            <el-input v-model="item.answer" style="width: 500px" placeholder="请输入答案"> </el-input>
            <i
              class="el-icon-remove btn"
              @click.prevent="removeProps(item.id)"
              v-if="index > 0 || ruleForm.list.length > 1"
            ></i>
            <i
              class="el-icon-circle-plus btn"
              @click="addProps"
              v-if="index >= 0 && index === ruleForm.list.length - 1"
            ></i>
          </el-form-item>
        </div>
      </div>
    </template>
    <div style="margin: 20px 0px; text-align: right">
      <el-pagination
        background
        :page-sizes="[10, 20, 40, 60, 80]"
        :page-size="tableFrom.limit"
        :current-page="tableFrom.page"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="pageChange"
      />
    </div>
    <el-form-item style="text-align: right; margin-top: 40px">
      <el-button @click="row.callback && row.callback()">取消</el-button>
      <el-button type="primary" @click="submitForm('ruleForm')">确定</el-button>
    </el-form-item>
  </el-form>
</template>
<script>
import { productQaasPage, productQaasSave, productQaasDelete } from '@/api/order';
export default {
  components: {},
  props: {
    row: {
      type: Object,
      required: false,
      default: () => {
        return {};
      },
    },
  },
  data() {
    return {
      total: 0,
      tableFrom: {
        page: 1,
        limit: 10,
      },
      ruleForm: {
        list: [{ question: '', answer: '' }],
      },
      rules: {},
    };
  },

  mounted() {
    this.getInfo();
  },

  methods: {
    // 校验
    validProps() {
      const peopleNum = this.ruleForm.list.some((item) => !item.question && !item.answer);
      if (peopleNum) {
        this.$message.warning(`请填写问题或答案`);
        return false;
      }
      return true;
    },
    addProps() {
      this.ruleForm.list.push({ id: '', question: '', answer: '' });
    },
    removeProps(id) {
      this.$modalSure(`确定要删除对话吗?`)
        .then(() => {
          productQaasDelete({ id }).then((res) => {
            this.getInfo();
            this.$message.success('删除成功');
          });
        })
        .catch(() => {});
    },

    getInfo() {
      productQaasPage({
        orderId: this.row.id,
        platformType: this.row.platformType,
        page: this.tableFrom.page,
        limit: this.tableFrom.limit,
      })
        .then((res) => {
          if (res.list.length) {
            this.ruleForm.list = res.list;
            this.total = res.total;
          } else {
            this.ruleForm.list = [{ id: '', question: '', answer: '' }];
          }
        })
        .catch((err) => {});
    },
    submitForm(formName) {
      this.$refs[formName].validate((valid) => {
        let PropsCondition = this.validProps();
        if (!PropsCondition) {
          return false;
        }
        if (valid && PropsCondition) {
          this.commit();
        }
      });
    },
    commit() {
      const params = {
        ...this.ruleForm,
        orderId: this.row.id,
      };
      productQaasSave(params)
        .then((res) => {
          this.$message.success('操作成功');
          this.row.callback(true);
        })
        .catch((err) => {});
    },
    handleSizeChange(val) {
      this.tableFrom.limit = val;
      this.getInfo();
    },
    pageChange(val) {
      this.tableFrom.page = val;
      this.getInfo();
    },
  },
};
</script>
<style lang="scss" scoped>
.btn {
  font-size: 20px;
  margin: 0 5px;
  cursor: pointer;
}
</style>
