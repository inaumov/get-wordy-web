<script>
import {getVocabularies} from '@/js/classes-api.js';
import {formatDateTime} from "@/js/utils.js";
import AddVocabularyModal from "@/components/modal/AddVocabularyModal.vue";

export default {
  name: 'ClassVocabularies',
  components: {AddVocabularyModal},
  props: ['classId'],
  data() {
    return {
      vocabularies: [],
    }
  },
  methods: {
    async getData() {
      const response = await getVocabularies(this.classId);
      this.vocabularies = await response.json();
    },
    openAddVocabularyModal() {
      this.$refs.addVocabularyModal.open();
    },
    formatDateTime
  },
  mounted() {
    this.getData()
  },
  computed: {
    hasVocabs() {
      return this.vocabularies && this.vocabularies.length > 0;
    }
  }
};
</script>

<template>
  <div>

    <div class="pb-2 border-bottom d-flex align-items-center justify-content-between">
      <h5 class="mb-0">Vocabularies</h5>
      <button
          type="button"
          class="btn btn-link btn-sm p-0 text-body text-decoration-none"
          v-on:click="openAddVocabularyModal()"
          title="Add vocabulary"
      >
        <i class="bi bi-plus"></i>
        Add vocabulary
      </button>
    </div>

    <ul v-if="hasVocabs" class="pt-3 list-group spaced-items" id="vocabularies">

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

    <div v-else class="d-flex justify-content-center p-5">
      <p class="lead">Loading vocabularies for the class...</p>
    </div>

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