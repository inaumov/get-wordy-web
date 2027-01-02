<script>
import Search from "@/components/Search.vue";
import RenameModal from "@/components/modal/RenameModal.vue";
import WordsheetTable from "@/components/classes/WordsheetTable.vue";
import DeleteModal from "@/components/modal/DeleteModal.vue";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";
import InformationModal from "@/components/modal/InformationModal.vue";

import {
  getVocabulary,
  updateVocabularyName,
  shareVocabulary,
  deleteVocabulary,
  addToVocabulary,
  removeWordFromClassVocabulary
} from '@/js/classes-api.js';
import {formatDateTime} from "@/js/utils.js";
import DataState from "@/components/DataState.vue";
import {useAuth} from '@/js/auth-check.js';
import {useRouter, useRoute} from "vue-router";

export default {
  components: {
    Search,
    RenameModal,
    DeleteModal,
    ConfirmationModal,
    InformationModal,
    WordsheetTable,
    DataState
  },
  props: ['classId', 'vocabId'],
  setup() {
    const router = useRouter();
    const route = useRoute();

    return {
      router,
      route,
      ...useAuth()
    };
  },
  data() {
    return {
      name: '',
      isShared: false,
      wordsList: [],
      updateTime: '',
      deleted: false,
      loadState: 'loading',
      removingWords: [],
    }
  },
  methods: {
    formatDateTime,
    async initialize() {
      const wordId = Number(this.route.query.addWordId);
      if (Number.isInteger(wordId) && wordId > 0) {
        try {
          const response = await addToVocabulary(this.classId, this.vocabId, wordId);
          if (!response?.ok) {
            this.showManualAddNotice();
          } else {
            await this.router.replace({
              query: {} // This preserves the current path and removes all query parameters.
            });
          }
        } catch (error) {
          console.error('Failed to attach a word to vocabulary:', error);
          this.showManualAddNotice();
        }
      }
      await this.loadVocabulary();
    },
    showManualAddNotice() {
      this.$refs.informationModal.open({
        title: 'Word was not added to this vocabulary',
        message: 'The word explanation was created, but it could not be attached to this vocabulary. You can add a word manually using Search.'
      });
    },
    async loadVocabulary() {
      this.loadState = 'loading';
      try {
        const response = await getVocabulary(this.classId, this.vocabId);
        if (!response.ok) {
          this.loadState = 'error';
          return;
        }
        const vocabulary = await response.json();
        this.name = vocabulary['name'];
        this.isShared = vocabulary['isShared'];
        this.updateTime = vocabulary['updateTime'];
        this.wordsList = vocabulary['words'] || [];
        this.loadState = 'loaded';
      } catch (error) {
        this.loadState = 'error';
        console.error('Failed to load class vocabulary:', error);
      }
    },
    openRenameModal() {
      this.$refs.renameModal.open();
    },
    openDeleteModal() {
      this.$refs.deleteModal.open();
    },

    async renameVocabulary(newName) {
      let response = await updateVocabularyName(this.classId, this.vocabId, newName);
      if (response.ok) {
        this.name = newName; // update model
        console.log('Name has been changed to:', newName, ', for vocabulary id =', this.vocabId);
        // todo success notification
      } else {
        alert('Failed')
        // todo failure notification
      }
    },
    async deleteVocabulary() {
      let response = await deleteVocabulary(this.classId, this.vocabId);
      if (response.ok) {
        this.deleted = true;
      } else {
        throw new Error('Vocabulary could not be deleted.');
      }
    },
    async addToLibrary() {
      // todo save vocabulary as theme into library
    },
    async shareAction() {
      const newVal = !this.isShared;
      let response = await shareVocabulary(this.classId, this.vocabId, newVal);
      if (response.ok) {
        this.isShared = newVal; // update model
        console.log('Is_shared flag has been changed to:', newVal, ', for vocabulary id =', this.vocabId);
        // todo success notification
      } else {
        alert('Error');
        // todo failure notification
      }
    },
    async handleAddToVocabulary(wordExplanation) {
      if (this.vocabularyContains(wordExplanation)) return false;
      try {
        const response = await addToVocabulary(this.classId, this.vocabId, wordExplanation.wordId);
        if (!response.ok) return false;
        const itemAdded = await response.json();
        if (itemAdded.wordId) this.wordsList.push(itemAdded);
        return true;
      } catch {
        return false;
      }
    },
    removeWordAction(row) {
      this.$refs.confirmationModal.open({
        title: 'Remove word?',
        message: `Remove “${row.lemma}” from this class vocabulary?`,
        confirmLabel: 'Remove word',
        pendingLabel: 'Removing…',
        onConfirm: () => this.removeClassVocabularyWord(row.wordId)
      });
    },
    async removeClassVocabularyWord(wordId) {
      if (this.removingWords.includes(wordId)) return;
      this.removingWords.push(wordId);
      try {
        const response = await removeWordFromClassVocabulary(this.classId, this.vocabId, wordId);
        if (!response.ok) {
          throw new Error('Word could not be removed from this class vocabulary.');
        }
        const index = this.wordsList.findIndex(obj => obj['wordId'] === wordId);
        if (index !== -1) this.wordsList.splice(index, 1);
      } finally {
        this.removingWords = this.removingWords.filter(id => id !== wordId);
      }
    },
    vocabularyContains(wordExplanation) {
      return this.wordsList.some((item) => {
        return item.lemma === wordExplanation.lemma
            && item.explanation.partOfSpeech === wordExplanation.explanation.partOfSpeech
      });
    },
  },
  async mounted() {
    await this.initialize();
  },
  computed: {
    hasNoWords() {
      return !(this.wordsList && this.wordsList.length > 0);
    },
    ids() {
      return this.wordsList.map(word => word.wordId);
    }
  }
};

</script>

<template>
  <div class="d-flex justify-content-start p-4">
    <router-link :to="{name: 'class-dashboard', params: {classId:this.classId}}" class="btn btn-secondary" title="Back">
      Back
    </router-link>
  </div>

  <DataState v-if="loadState === 'loading'" state="loading" title="Loading class vocabulary…"/>
  <DataState v-else-if="loadState === 'error'" state="error" title="Class vocabulary could not be loaded"/>

  <div v-else class="">

    <div class="p-4 py-3">

      <!-- vocab name left / actions dropdown right -->

      <div class="d-flex justify-content-between align-items-start pb-5 border-bottom">

        <div class="vocab-card p-3 rounded w-75">
          <div class="d-flex align-items-center justify-content-between">
            <!-- vocab name -->
            <span class="name">{{ name }}</span>
            <!-- shared date aligned right -->
            <span v-if="isShared" class="text-success">
              Shared<i class="bi bi-dot"></i>{{ formatDateTime(updateTime) }}
            </span>
            <span v-else class="text-secondary">
              <i class="bi bi-dot"></i>Not shared
            </span>
          </div>
          <!-- words total -->
          <div v-if="wordsList.length" class="my-1">
            <span class="text-muted">Words total: {{ wordsList.length }}</span>
          </div>
        </div>

        <div class="ms-auto">
          <button
              class="btn btn-light dropdown-toggle"
              type="button"
              data-bs-toggle="dropdown"
          >
            Actions
          </button>

          <ul class="dropdown-menu">

            <li v-if="permissions?.includes('P_MANAGE_LEMMA')">
              <router-link
                  :to="{name: 'add-explanation', params: {classId: this.classId, vocabId: this.vocabId}}"
                  class="dropdown-item"
              >
                Add lemma manually
              </router-link>
            </li>

            <li>
              <a class="dropdown-item" href="#" @click.prevent="openRenameModal">
                Rename
              </a>
            </li>

            <li>
              <a class="dropdown-item" href="#" @click.prevent="">
                <span class="me-1">Print PDF</span>
                <i class="bi bi-file-earmark-pdf"></i>
              </a>
            </li>

            <li>
              <a class="dropdown-item" style="color: firebrick" href="#" @click.prevent="openDeleteModal">
                Delete
              </a>
            </li>

          </ul>
        </div>
      </div>
    </div>

    <search class="p-4" :on-add-to-vocabulary="handleAddToVocabulary" :vocab-word-ids="this.ids"/>
    <DataState v-if="hasNoWords" state="empty" title="No words in this class vocabulary"
               message="Add words to make them available to the class"/>
    <wordsheet-table v-else class="p-4 pt-5" v-bind="{items: this.wordsList}">
      <template #actions="{ row }">
        <router-link v-if="permissions?.includes('P_MANAGE_LEMMA')"
                     :to="{ name: 'edit-explanation', params: { classId: this.classId, vocabId: this.vocabId, wordId: row?.wordId}}"
                     class="btn btn-md"
                     title="Edit lemma"
        >
          <i class="bi bi-pencil-square"></i>
        </router-link>

        <button
            class="btn btn-md"
            @click="removeWordAction(row)"
            :disabled="removingWords.includes(row?.wordId)"
            title="Remove"
        >
          <i class="bi bi-x-lg"></i>
        </button>
      </template>
    </wordsheet-table>

    <!-- submit -->
    <div class="d-flex justify-content-end p-4">
      <button type="button" class="btn btn-primary border btn-md" v-on:click="shareAction()"
              :disabled="hasNoWords">
        {{ this.isShared === false ? 'Share' : 'Stop sharing' }}
      </button>
    </div>

    <RenameModal
        ref="renameModal"
        modal-name="vocabulary"
        :current-name="this.name"
        :on-submit="renameVocabulary"
    />

    <DeleteModal
        ref="deleteModal"
        modal-name="vocabulary"
        :item-name="this.name"
        :on-submit="deleteVocabulary"
    />
    <ConfirmationModal ref="confirmationModal"/>
    <InformationModal ref="informationModal"/>

  </div>
</template>

<style scoped>
.vocab-card {
  border-radius: 0.5rem;
  background: lightgrey;
}

.vocab-card .name {
  font-size: 1.25rem;
  font-weight: bold;
}

.dropdown-toggle {
  background-color: #f8f9fa;
}

.dropdown-item:hover {
  background-color: #e9ecef;
}
</style>
