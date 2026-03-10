<template>
    <div class="category-container">
      <el-card>
        <template #header>
          <span>分类管理</span>
          <el-button type="primary" style="float: right" @click="handleAdd">新增分类</el-button>
        </template>
  
        <el-table :data="categoryList" border stripe>
          <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
          <el-table-column prop="categoryName" label="分类名称" width="180"></el-table-column>
          <el-table-column prop="categoryAlias" label="分类别名" width="180"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" align="center"></el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="180" align="center"></el-table-column>
          <el-table-column label="操作" width="180" align="center" fixed="right">
            <template #default="scope">
              <el-button type="primary" text @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
  
      <!-- 新增/编辑分类弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑分类' : '新增分类'"
        width="500px"
      >
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
          <el-form-item label="分类名称" prop="categoryName">
            <el-input v-model="form.categoryName" placeholder="请输入分类名称"></el-input>
          </el-form-item>
          <el-form-item label="分类别名" prop="categoryAlias">
            <el-input v-model="form.categoryAlias" placeholder="请输入分类别名"></el-input>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </template>
  
  <script setup>
  import { ref, reactive, onMounted } from 'vue'
  import { ElMessageBox, ElMessage } from 'element-plus'
  import { getCategoryListAPI, addCategoryAPI, updateCategoryAPI, deleteCategoryAPI } from '@/api/category'
  
  // 分类列表
  const categoryList = ref([])
  // 弹窗显隐
  const dialogVisible = ref(false)
  // 是否编辑模式
  const isEdit = ref(false)
  // 表单ref
  const formRef = ref()
  
  // 表单数据
  const form = ref({
    id: undefined,
    categoryName: '',
    categoryAlias: ''
  })
  
  // 表单校验规则
  const rules = reactive({
    categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
    categoryAlias: [{ required: true, message: '请输入分类别名', trigger: 'blur' }]
  })
  
  // 获取分类列表
  const getCategoryList = async () => {
    const res = await getCategoryListAPI()
    categoryList.value = res.data
  }
  
  // 新增分类
  const handleAdd = () => {
    isEdit.value = false
    form.value = { id: undefined, categoryName: '', categoryAlias: '' }
    dialogVisible.value = true
  }
  
  // 编辑分类
  const handleEdit = (row) => {
    isEdit.value = true
    form.value = { ...row }
    dialogVisible.value = true
  }
  
  // 提交表单
  const handleSubmit = async () => {
    await formRef.value.validate()
    if (isEdit.value) {
      // 编辑
      await updateCategoryAPI(form.value)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await addCategoryAPI(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getCategoryList()
  }
  
  // 删除分类
  const handleDelete = (id) => {
    ElMessageBox.confirm('确定要删除该分类吗？分类下的日记也会被删除！', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      await deleteCategoryAPI(id)
      ElMessage.success('删除成功')
      getCategoryList()
    }).catch(() => {})
  }
  
  // 页面加载
  onMounted(() => {
    getCategoryList()
  })
  </script>
  
  <style scoped>
  .category-container {
    max-width: 1000px;
    margin: 0 auto;
  }
  </style>