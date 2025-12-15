<template>
  <div class="divBox">
    <el-form :rules="rules" ref="tableFrom" inline :model="tableFrom">
      <el-form-item label="订单金额:" prop="price">
        <el-input v-model="tableFrom.price" placeholder="请输入订单金额" style="width: 200px" clearable></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="small" @click="search('tableFrom')">查询</el-button>
        <el-button size="small" @click="reset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="tableData.data" @row-click="handleRowClick">
      <el-table-column label="选择" width="55" align="center">
        <template #default="scope">
          <el-radio v-model="tableFrom.orderId" :label="scope.row.id" />
        </template>
      </el-table-column>
      <el-table-column type="index" width="60" label="序号" align="center" />
      <el-table-column prop="price" label="商品金额" align="center"> </el-table-column>
      <el-table-column prop="name" label="商品名称" align="center" show-overflow-tooltip> </el-table-column>
    </el-table>
    <div style="margin: 20px 0px; text-align: right">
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
    <div style="margin: 20px 0px; text-align: center">
      <el-button @click="row.callback && row.callback()">取 消</el-button>
      <el-button type="primary" @click="editCommit">保存</el-button>
    </div>
  </div>
</template>

<script>
import { productQueryByPrice } from '@/api/product';
import { orderEditPrice } from '@/api/order';
export default {
  props: {
    row: {
      type: Object,
      default: () => {},
    },
  },
  data() {
    return {
      tableFrom: {
        platformType: this.row.platformType,
        // productId: this.row.productId,
        page: 1,
        limit: 10,
        price: '',
        orderId: null,
      },
      slectData: {},
      rules: {
        price: [
          // { required: true, message: '请输入订单金额', trigger: 'blur' },
          {
            pattern: /^[0-9]+(\.[0-9]{1,2})?$/,
            message: '请输入有效的金额（最多两位小数）',
            trigger: 'blur',
          },
        ],
      },
      tableData: {
        data: [],
        total: 0,
      },
    };
  },
  mounted() {
    this.getList();
  },
  methods: {
    handleRowClick(row, column, event) {
      if (event.target.tagName === 'INPUT') {
        return;
      }
      console.log('[ row ] >', row);
      this.slectData = row;
    },
    getList() {
      productQueryByPrice(this.tableFrom).then((res) => {
        this.tableData.data = res.list || [];
        this.tableData.total = res.total;
      });
    },
    search(formName) {
      this.$refs[formName].validate((valid) => {
        if (valid) {
          this.getList();
        } else {
          return false;
        }
      });
    },
    reset() {
      this.tableFrom.page = 1;
      this.tableFrom.price = '';
      this.getList();
    },
    editCommit() {
      if (!this.slectData.id) {
        return this.$message.warning('请选择一条数据保存');
      }
      const params = {
        platformType: this.row.platformType,
        productId: this.slectData.id,
        orderId: this.row.id,
        price: this.slectData.price,
      };
      orderEditPrice(params).then((res) => {
        this.row.callback(true);
        this.$message.success('修改成功');
      });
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

<style lang="scss" scoped>
::v-deep .el-radio__label {
  display: none;
}
</style>
