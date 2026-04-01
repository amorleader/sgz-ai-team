<template>
  <MainLayout>
    <div class="page">
      <h2>资产库</h2>
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="card">
            <div class="section-head">
              <h3>武将列表</h3>
              <el-button type="primary" plain @click="toggleBatchEdit">{{ batchEdit ? '取消批量修改' : '批量修改红度' }}</el-button>
            </div>
            <el-space wrap style="margin-bottom: 12px;">
              <el-input v-model="heroKeyword" placeholder="搜索武将" clearable @input="loadHeroes" />
              <el-select v-model="heroFaction" placeholder="阵营筛选" clearable @change="loadHeroes" style="width: 140px;">
                <el-option label="蜀国" value="蜀国" />
                <el-option label="魏国" value="魏国" />
                <el-option label="吴国" value="吴国" />
                <el-option label="群雄" value="群雄" />
              </el-select>
            </el-space>
            <el-table :data="heroes" row-key="id">
              <el-table-column prop="heroName" label="武将" />
              <el-table-column label="红度">
                <template #default="scope">
                  <el-input-number v-if="batchEdit" v-model="scope.row.redStarLevel" :min="0" :max="5" />
                  <span v-else>{{ scope.row.redStarLevel }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="faction" label="阵营" />
            </el-table>
            <div v-if="batchEdit" class="footer-actions">
              <el-button type="primary" @click="saveBatchStars">保存</el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="card">
            <h3>战法列表</h3>
            <el-space wrap style="margin-bottom: 12px;">
              <el-input v-model="tacticKeyword" placeholder="搜索战法" clearable @input="loadTactics" />
              <el-select v-model="tacticType" placeholder="战法类型筛选" clearable @change="loadTactics" style="width: 140px;">
                <el-option label="指挥" value="指挥" />
                <el-option label="主动" value="主动" />
                <el-option label="被动" value="被动" />
                <el-option label="兵种" value="兵种" />
              </el-select>
            </el-space>
            <el-table :data="tactics">
              <el-table-column prop="tacticName" label="战法" />
              <el-table-column prop="tacticType" label="类型" />
            </el-table>
          </div>
        </el-col>
      </el-row>
      <RosterManagePage />
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import MainLayout from '../../layouts/MainLayout.vue';
import { api } from '../../api';
import RosterManagePage from './RosterManagePage.vue';

const heroes = ref<any[]>([]);
const tactics = ref<any[]>([]);
const heroKeyword = ref('');
const heroFaction = ref('');
const tacticKeyword = ref('');
const tacticType = ref('');
const batchEdit = ref(false);

const loadHeroes = async () => {
  heroes.value = (await api.listHeroes({ keyword: heroKeyword.value || undefined, faction: heroFaction.value || undefined })).data.data.items;
};

const loadTactics = async () => {
  tactics.value = (await api.listTactics({ keyword: tacticKeyword.value || undefined, tacticType: tacticType.value || undefined })).data.data.items;
};

const toggleBatchEdit = () => {
  batchEdit.value = !batchEdit.value;
};

const saveBatchStars = async () => {
  await api.upsertHeroes(heroes.value.map((item) => ({
    heroName: item.heroName,
    redStarLevel: item.redStarLevel ?? 0,
    faction: item.faction,
  })));
  ElMessage.success('批量红度修改成功');
  batchEdit.value = false;
  await loadHeroes();
};

onMounted(async () => {
  await loadHeroes();
  await loadTactics();
});
</script>

<style scoped>
.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.footer-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
