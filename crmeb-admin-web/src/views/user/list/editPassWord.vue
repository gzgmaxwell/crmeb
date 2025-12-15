<template>
  <div>
    <el-form :model="ruleForm" :rules="rules" ref="ruleForm" label-width="80px" class="demo-ruleForm">
      <el-form-item label="登录密码" prop="pwd">
        <el-input
          placeholder="请输入6位纯数字密码"
          autocomplete="new-password"
          v-model="ruleForm.pwd"
          type="password"
          clearable
          show-password
        />
      </el-form-item>

      <el-form-item label="确认密码" prop="qrpassword">
        <el-input placeholder="请输入确认密码" v-model="ruleForm.qrpassword" type="password" clearable show-password />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submitForm('ruleForm')">确定</el-button>
        <el-button @click="row.callback && row.callback()">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>
<script>
import JSEncrypt from 'jsencrypt';
import { getKey, saveOrUpdateUser } from '@/api/user';
import { Debounce } from '@/utils/validate';
export default {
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
      key: '',
      sign: '',
      ruleForm: {
        pwd: '',
        qrpassword: '',
      },
      rules: {
        pwd: [
          { required: true, message: '请输入登录密码', trigger: 'blur' },
          { min: 6, max: 6, message: '密码必须为6位数字', trigger: 'blur' },
          { pattern: /^\d+$/, message: '密码必须为数字', trigger: 'blur' },
        ],
        qrpassword: [
          { required: true, message: '请输入确认密码', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value !== this.ruleForm.pwd) {
                callback(new Error('确认密码必须和登录密码一致'));
              } else {
                callback();
              }
            },
            trigger: 'blur',
          },
        ],
      },
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.passwordEncrypt();
    });
  },
  methods: {
    // 获取加密key
    passwordEncrypt() {
      getKey().then((res) => {
        this.key = res.key;
        this.sign = res.sign;
      });
    },
    submitForm: Debounce(function (formName) {
      this.$refs[formName].validate((valid) => {
        if (valid) {
          const encrypt = new JSEncrypt();
          encrypt.setPublicKey(this.key);
          let encryptedPassword = encrypt.encrypt(this.ruleForm.pwd);
          const params = {
            id: this.row.id,
            pwd: encryptedPassword,
            sign: this.sign,
          };
          saveOrUpdateUser(params)
            .then(() => {
              this.$message.success('修改密码成功');
              this.row.callback(true);
            })
            .catch(() => {});
        } else {
          return false;
        }
      });
    }),
  },
};
</script>
