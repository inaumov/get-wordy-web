<script>
import {getVocabularies} from '@/js/classes-api.js';
import {formatDateTime} from "@/js/utils.js";
import AddVocabularyModal from "@/components/modal/AddVocabularyModal.vue";
import DataState from "@/components/DataState.vue";

export default {
  name: 'ClassVocabularies',
  components: {
    AddVocabularyModal,
    DataState
  },
  props: ['classId'],
  data() {
    return {
      vocabularies: [],
      loadState: 'loading',
    }
  },
  methods: {
    async getData() {
      this.loadState = 'loading';
      try {
        const response = await getVocabularies(this.classId);
        if (!response.ok) {
          this.loadState = 'error';
          return;
        }
        this.vocabularies = await response.json();
        this.loadState = this.vocabularies.length ? 'loaded' : 'empty';
      } catch (error) {
        this.loadState = 'error';
        console.error('Failed to load class vocabularies:', error);
      }
    },
    openAddVocabularyModal() {
      this.$refs.addVocabularyModal.open();
    },
    handleVocabularySource(type) {
      switch (type) {
        case 'manually':
          this.$refs.createModal.open();
          break;
      }
    },
    formatDateTime
  },
  mounted() {
    this.getData()
  }
};
</script>

<template>
  <div>

    <div class="pb-2 border-bottom d-flex align-items-center justify-content-between">
      <h5 class="mb-0">Vocabularies</h5>
      <button
          type="button"
          class="btn btn-link btn-md p-0 text-body text-decoration-none"
          v-on:click="openAddVocabularyModal()"
          title="Add vocabulary"
      >
        <i class="bi bi-plus"></i>
        Add vocabulary
      </button>
    </div>

    <DataState v-if="loadState === 'loading'" state="loading" title="Loading class vocabularies…" />
    <DataState v-else-if="loadState === 'empty'" state="empty" title="No class vocabularies yet" message="This class does not have any vocabularies" />
    <DataState v-else-if="loadState === 'error'" state="error" title="Class vocabularies could not be loaded" />

    <ul v-else-if="loadState === 'loaded'" class="pt-3 list-group spaced-items" id="vocabularies">

      <li
          v-for="vocabulary in vocabularies"
          :key="vocabulary['vocabId']"
          class="list-group-item vocab-item border rounded px-3 py-1">

        <div class="row d-flex align-items-center">
          <router-link
              :to="{ name: 'vocabulary', params: { classId: this.classId, vocabId : vocabulary['vocabId']}}"
              class="col py-2 text-decoration-none text-dark">
            <span class="text-start">
              {{ vocabulary['name'] }}
            </span>
          </router-link>
          <!-- displaying total count as a badge -->
          <div class="col-auto text-end">
            <span class="badge bg-success rounded-pill">{{ vocabulary['wordsTotal'] }} words</span>
          </div>
          <!-- displaying whether the item is shared or not (optional property) -->
          <div class="col text-end">
            <span v-if="vocabulary.isShared" class="text-success">
              Last update: {{ formatDateTime(vocabulary['updateTime']) }}
            </span>
            <span v-else class="text-secondary">
              Not shared
            </span>
          </div>
        </div>
      </li>
    </ul>

    <AddVocabularyModal
        ref="addVocabularyModal"
        @select="handleVocabularySource"
    />

  </div>
</template>

<style>
#vocabularies > a:hover {
  background-color: #f8f9fa;
  cursor: pointer;
}

.spaced-items .vocab-item + .vocab-item {
  margin-top: 0.75rem;
}
</style>