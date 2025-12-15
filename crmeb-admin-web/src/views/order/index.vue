<template>
  <div class="divBox relative">
    <el-card class="box-card mt14" :body-style="{ padding: '0 20px 20px' }" shadow="never" :bordered="false">
      <el-tabs class="list-tabs" v-model="activeName" @tab-click="handleSearchList">
        <el-tab-pane name="SELL" label="出售订单">
          <orderList orderType="SELL" v-if="activeName == 'SELL'" />
        </el-tab-pane>
        <el-tab-pane name="BUY" label="购买订单">
          <orderList orderType="BUY" v-if="activeName == 'BUY'" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import orderList from './components/orderList';
export default {
  components: {
    orderList,
  },
  data() {
    return {
      activeName: 'SELL',
    };
  },
  mounted() {},
  methods: {
    handleSearchList() {},
  },
};
</script>
<style lang="scss" scoped></style>
