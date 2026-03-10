<template>
    <div class="diary-list-container">
      <el-card class="filter-card">
        <el-form :model="filterForm" inline>
          <el-form-item label="日记分类">
            <el-select v-model="filterForm.categoryId" placeholder="全部分类" clearable style="width: 180px">
              <el-option
                v-for="item in categoryList"
                :key="item.id"
                :label="item.categoryName"
                :value="item.id"
              ></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="保存状态">
            <el-select v-model="filterForm.state" placeholder="全部状态" clearable style="width: 180px">
              <el-option label="已发布" value="已发布"></el-option>
              <el-option label="草稿" value="草稿"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getDiaryList">查询</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="add-btn">
          <el-button type="primary" @click="$router.push('/diary/add')">写日记</el-button>
        </div>
      </el-card>
  
      <el-card>
        <el-table :data="diaryList" border stripe>
          <el-table-column prop="title" label="日记标题" min-width="200"></el-table-column>
          <el-table-column prop="categoryName" label="所属分类" width="120" align="center"></el-table-column>
          <el-table-column prop="state" label="保存状态" width="100" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.state === '已发布' ? 'success' : 'info'">
                {{ scope.row.state }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" align="center"></el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="scope">
              <el-button type="primary" text @click="handleEdit(scope.row.id)">编辑</el-button>
              <el-button type="danger" text @click="handleDelete(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
  
        <!-- 分页（严格匹配接口文档分页参数） -->
        <el-pagination
          v-model:current-page="filterForm.pageNum"
          v-model:page-size="filterForm.pageSize"
          :total="total"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getDiaryList"
          @current-change="getDiaryList"
          class="pagination"
        ></el-pagination>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessageBox, ElMessage } from 'element-plus'
  // 适配diary.js的API引用
  import { getDiaryListAPI, deleteDiaryAPI } from '@/api/diary'
  import { getCategoryListAPI } from '@/api/category'
  
  const router = useRouter()
  
  // 分类列表
  const categoryList = ref([])
  // 日记列表
  const diaryList = ref([])
  // 总条数
  const total = ref(0)
  
  // 筛选表单（严格匹配接口文档3.5的请求参数）
  const filterForm = ref({
    pageNum: 1,
    pageSize: 10,
    categoryId: undefined,
    state: undefined
  })
  
  // 获取分类列表
  const getCategoryList = async () => {
    const res = await getCategoryListAPI()
    categoryList.value = res.data
  }
  
  // 获取日记列表（严格调用接口文档3.5的/article接口）
  const getDiaryList = async () => {
    const res = await getDiaryListAPI(filterForm.value)
    diaryList.value = res.data.items
    total.value = res.data.total
    // 给日记匹配分类名称
    diaryList.value.forEach(diary => {
      const category = categoryList.value.find(item => item.id === diary.categoryId)
      diary.categoryName = category?.categoryName || '未分类'
    })
  }
  
  // 重置筛选
  const resetFilter = () => {
    filterForm.value = {
      pageNum: 1,
      pageSize: 10,
      categoryId: undefined,
      state: undefined
    }
    getDiaryList()
  }
  
  // 编辑日记
  const handleEdit = (id) => {
    router.push(`/diary/edit/${id}`)
  }
  
  // 删除日记（严格调用接口文档3.4的/article接口）
  const handleDelete = (id) => {
    ElMessageBox.confirm('确定要删除这篇日记吗？删除后无法恢复！', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      await deleteDiaryAPI(id)
      ElMessage.success('删除成功')
      getDiaryList()
    }).catch(() => {})
  }
  
  // 页面加载时获取数据
  onMounted(() => {
    getCategoryList()
    getDiaryList()
  })
  </script>
  
  <style scoped>
  .diary-list-container {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  .filter-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .pagination {
    margin-top: 20px;
    text-align: right;
  }
  </style>