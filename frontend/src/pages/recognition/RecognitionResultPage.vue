<template>
  <MainLayout>
    <div class="page">
      <h2>资产库</h2>
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="card">
            <div class="section-head">
              <h3>武将列表</h3>
              <el-space>
                <el-button type="danger" plain :disabled="heroSelections.length === 0" @click="batchDeleteHeroes">批量删除选中武将</el-button>
                <el-button type="danger" plain @click="clearAllHeroes">一键清空所有武将</el-button>
                <el-button type="primary" plain @click="toggleBatchEdit">{{ batchEdit ? '取消批量修改' : '批量修改红度' }}</el-button>
              </el-space>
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
            <el-table :data="heroes" row-key="id" @selection-change="onHeroSelectionChange">
              <el-table-column type="selection" width="48" />
              <el-table-column prop="heroName" label="武将" />
              <el-table-column label="红度">
                <template #default="scope">
                  <el-input-number v-if="batchEdit" v-model="scope.row.redStarLevel" :min="0" :max="5" />
                  <span v-else>{{ scope.row.redStarLevel }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="faction" label="阵营" />
              <el-table-column label="兵种适性" min-width="110">
                <template #default="scope">
                  <span v-if="scope.row.armsAdapt">
                    <el-tag
                      v-for="(grade, arm) in scope.row.armsAdapt"
                      :key="arm"
                      size="small"
                      :type="grade === 'S' ? 'danger' : grade === 'A' ? 'warning' : 'info'"
                      style="margin:1px"
                    >{{ arm }}{{ grade }}</el-tag>
                  </span>
                  <span v-else class="text-muted">—</span>
                </template>
              </el-table-column>
              <el-table-column label="自带战法" min-width="120">
                <template #default="scope">
                  <span v-if="scope.row.uniqueTactic">
                    {{ scope.row.uniqueTactic }}
                    <el-tag size="small" type="success" style="margin-left:4px">{{ scope.row.uniqueTacticType }}</el-tag>
                  </span>
                  <span v-else class="text-muted">—</span>
                </template>
              </el-table-column>
              <el-table-column label="缘分" min-width="100">
                <template #default="scope">
                  <el-tooltip v-if="scope.row.fateGroup" :content="scope.row.fateMembers" placement="top">
                    <el-tag size="small">{{ scope.row.fateGroup }}</el-tag>
                  </el-tooltip>
                  <span v-else class="text-muted">—</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="90">
                <template #default="scope">
                  <el-button type="danger" text @click="deleteHero(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="batchEdit" class="footer-actions">
              <el-button type="primary" @click="saveBatchStars">保存</el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="card">
            <div class="section-head">
              <h3>战法列表</h3>
              <el-space>
                <el-button type="danger" plain :disabled="tacticSelections.length === 0" @click="batchDeleteTactics">批量删除选中战法</el-button>
                <el-button type="danger" plain @click="clearAllTactics">一键清空所有战法</el-button>
              </el-space>
            </div>
            <el-space wrap style="margin-bottom: 12px;">
              <el-input v-model="tacticKeyword" placeholder="搜索战法" clearable @input="loadTactics" />
              <el-select v-model="tacticType" placeholder="战法类型筛选" clearable @change="loadTactics" style="width: 140px;">
                <el-option label="指挥" value="指挥" />
                <el-option label="主动" value="主动" />
                <el-option label="被动" value="被动" />
                <el-option label="兵种" value="兵种" />
              </el-select>
            </el-space>
            <el-table :data="tactics" @selection-change="onTacticSelectionChange">
              <el-table-column type="selection" width="48" />
              <el-table-column prop="tacticName" label="战法" />
              <el-table-column prop="tacticType" label="类型" />
              <el-table-column label="操作" width="90">
                <template #default="scope">
                  <el-button type="danger" text @click="deleteTactic(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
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
import { ElMessage, ElMessageBox } from 'element-plus';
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
const heroSelections = ref<any[]>([]);
const tacticSelections = ref<any[]>([]);

const loadHeroes = async () => {
  heroes.value = (await api.listHeroes({ keyword: heroKeyword.value || undefined, faction: heroFaction.value || undefined })).data.data.items;
};

const loadTactics = async () => {
  tactics.value = (await api.listTactics({ keyword: tacticKeyword.value || undefined, tacticType: tacticType.value || undefined })).data.data.items;
};

const toggleBatchEdit = () => {
  batchEdit.value = !batchEdit.value;
};

const onHeroSelectionChange = (rows: any[]) => {
  heroSelections.value = rows;
};

const onTacticSelectionChange = (rows: any[]) => {
  tacticSelections.value = rows;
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

const deleteHero = async (id: number) => {
  await api.deleteHero(id);
  ElMessage.success('武将已删除');
  await loadHeroes();
};

const deleteTactic = async (id: number) => {
  await api.deleteTactic(id);
  ElMessage.success('战法已删除');
  await loadTactics();
};

const batchDeleteHeroes = async () => {
  await ElMessageBox.confirm(`确认删除选中的 ${heroSelections.value.length} 个武将吗？`, '二次确认', {
    type: 'warning',
    confirmButtonText: '确认删除',
    cancelButtonText: '取消',
  });
  await api.batchDeleteHeroes(heroSelections.value.map((x) => x.id));
  ElMessage.success('已批量删除武将');
  heroSelections.value = [];
  await loadHeroes();
};

const batchDeleteTactics = async () => {
  await ElMessageBox.confirm(`确认删除选中的 ${tacticSelections.value.length} 个战法吗？`, '二次确认', {
    type: 'warning',
    confirmButtonText: '确认删除',
    cancelButtonText: '取消',
  });
  await api.batchDeleteTactics(tacticSelections.value.map((x) => x.id));
  ElMessage.success('已批量删除战法');
  tacticSelections.value = [];
  await loadTactics();
};

const clearAllHeroes = async () => {
  await ElMessageBox.confirm('确认清空当前账号下的全部武将吗？', '二次确认', {
    type: 'warning',
    confirmButtonText: '确认清空',
    cancelButtonText: '取消',
  });
  await api.clearHeroes();
  ElMessage.success('武将已清空');
  await loadHeroes();
};

const clearAllTactics = async () => {
  await ElMessageBox.confirm('确认清空当前账号下的全部战法吗？', '二次确认', {
    type: 'warning',
    confirmButtonText: '确认清空',
    cancelButtonText: '取消',
  });
  await api.clearTactics();
  ElMessage.success('战法已清空');
  await loadTactics();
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
