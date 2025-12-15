<template>
  <div class="divBox">
    <el-card
      :bordered="false"
      shadow="never"
      class="ivu-mt"
      :body-style="{ padding: 0 }"
      v-hasPermi="['platform:user:page:list']"
    >
      <div class="padding-add">
        <el-form
          ref="userFrom"
          :model="userFrom"
          label-width="66px"
          label-position="right"
          @submit.native.prevent
          inline
        >
          <div class="acea-row search-form">
            <div class="search-form-box">
              <el-form-item>
                <el-input
                  v-model.trim="userFrom.nikename"
                  placeholder="请输入姓名"
                  size="small"
                  clearable
                  class="selWidth"
                  @keyup.enter.native="userSearchs"
                />
              </el-form-item>
              <el-form-item>
                <el-input
                  v-model.trim="userFrom.phone"
                  @keyup.enter.native="userSearchs"
                  placeholder="请输入登录账号"
                  size="small"
                  clearable
                  class="selWidth"
                />
              </el-form-item>
            </div>
            <el-form-item class="search-form-sub">
              <el-button type="primary" size="small" @click="userSearchs">搜索</el-button>
              <el-button size="small" @click="reset('userFrom')" class="ResetSearch">重置</el-button>
              <el-button type="primary" size="small" @click="add">新增</el-button>
            </el-form-item>
          </div>
        </el-form>
      </div>
    </el-card>
    <el-card class="box-card mt10" :body-style="{ padding: '10px' }" shadow="never" :bordered="false">
      <el-table
        ref="table"
        v-loading="listLoading"
        :data="tableData.data"
        size="small"
        highlight-current-row
        class="mt20"
      >
        <el-table-column prop="randomId" label="ID" min-width="80" align="center" />
        <el-table-column label="头像" min-width="80" align="center">
          <template slot-scope="scope">
            <div class="demo-image__preview line-heightOne">
              <el-image :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="姓名" min-width="160" align="center">
          <template slot-scope="scope">
            <!-- <span :class="scope.row.isLogoff ? 'red' : ''"
              >{{ scope.row.nickname | filterEmpty }} | {{ scope.row.sex | sexFilter }}</span
            > -->
            <span :class="scope.row.isLogoff ? 'red' : ''">{{ scope.row.nickname | filterEmpty }}</span>
            <span :class="scope.row.isLogoff ? 'red' : ''" v-if="scope.row.isLogoff == true">|</span>
            <span v-if="scope.row.isLogoff" class="red">(已注销)</span>
          </template>
        </el-table-column>
        <el-table-column label="登录账号" min-width="100" align="center">
          <template slot-scope="scope">
            <span>{{ scope.row.phone | filterEmpty }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="120">
          <template slot-scope="scope">
            <a @click="editUser(scope.row)" v-hasPermi="['platform:user:update']">编辑</a>
            <el-divider direction="vertical"></el-divider>
            <a @click="changePassword(scope.row)">修改密码</a>
          </template>
        </el-table-column>
      </el-table>
      <div class="block">
        <el-pagination
          background
          :page-sizes="[10, 20, 30, 60, 80]"
          :page-size="userFrom.limit"
          :current-page="userFrom.page"
          layout="total, sizes, prev, pager, next, jumper"
          :total="tableData.total"
          @size-change="handleSizeChange"
          @current-change="pageChange"
        />
      </div>
    </el-card>
    <!--编辑-->
    <el-dialog :title="userInfo.id ? '编辑' : '新建'" :visible.sync="visible" width="30%">
      <edit v-if="visible" :userInfo="userInfo" class="dialog-bottom"></edit>
    </el-dialog>
    <el-dialog title="修改密码" :visible.sync="passwordVisible" width="30%" :close-on-click-modal="false">
      <editPassWord :row="passwordRow" v-if="passwordVisible" />
    </el-dialog>
  </div>
</template>

<script>
import { userListApi } from '@/api/user';
import detailUser from '@/components/detailUser';
import edit from './edit';
import editPassWord from './editPassWord';
import levelEdit from './level';
import userList from '@/components/userList';
import couponList from '../components/couponList';
import giftToMembers from '../components/giftToMembers';
import { checkPermi } from '@/utils/permission'; // 权限判断函数
export default {
  name: 'UserIndex',
  components: { edit, userList, levelEdit, detailUser, couponList, giftToMembers, editPassWord },
  filters: {
    sexFilter(status) {
      const statusMap = {
        0: '未知',
        1: '男',
        2: '女',
        3: '保密',
      };
      return statusMap[status];
    },
  },
  data() {
    return {
      visible: false,
      passwordVisible: false,
      keywords: '',
      listLoading: true,
      tableData: {
        data: [],
        total: 0,
      },
      userFrom: {
        nikename: '',
        phone: '',
        page: 1,
        limit: 10,
      },
      userInfo: {},
      passwordRow: {},
    };
  },
  mounted() {
    if (checkPermi(['platform:user:page:list'])) this.getList(1);
  },
  methods: {
    checkPermi,
    reset() {
      this.userFrom = {
        province: '',
        city: '',
        page: 1,
        limit: 10,
        nikename: '',
        phone: '',
      };
      this.getList();
    },
    add() {
      this.visible = true;
      this.userInfo = {
        callback: (data) => {
          if (data) {
            this.getList();
          }
          this.visible = false;
        },
      };
    },
    editUser(row) {
      this.visible = true;
      this.userInfo = {
        ...row,
        callback: (data) => {
          if (data) {
            this.getList();
          }
          this.visible = false;
        },
      };
    },
    //修改密码
    changePassword(row) {
      this.passwordVisible = true;
      this.passwordRow = {
        ...row,
        callback: (data) => {
          if (data) {
            this.getList();
          }
          this.passwordVisible = false;
        },
      };
    },
    // 搜索
    userSearchs() {
      this.userFrom.page = 1;
      this.getList();
    },
    // 列表
    getList(num) {
      this.listLoading = true;
      this.userFrom.page = num ? num : this.userFrom.page;
      this.userFrom.nikename = encodeURIComponent(this.userFrom.nikename);
      this.userFrom.phone = encodeURIComponent(this.userFrom.phone);
      userListApi(this.userFrom)
        .then((res) => {
          this.tableData.data = res.list;
          this.tableData.total = res.total;
          this.listLoading = false;
        })
        .catch(() => {
          this.listLoading = false;
        });
    },
    pageChange(page) {
      this.userFrom.page = page;
      this.getList();
    },
    handleSizeChange(val) {
      this.userFrom.limit = val;
      this.getList(1);
    },
    // 删除
    // handleDelete(id, idx) {
    //   this.$modalSure().then(() => {
    //     productDeleteApi(id).then(() => {
    //       this.$message.success('删除成功');
    //       handleDeleteTable(this.tableData.data.length, this.userFrom);
    //       this.getList();
    //     });
    //   });
    // },
  },
};
</script>

<style scoped lang="scss">
.red {
  color: #ed4014;
}

::v-deep .el-dialog__title {
  font-weight: 600 !important;
}
</style>
