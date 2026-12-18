<script>
import {useRouter} from "vue-router";
import CardsTable from "@/components/cards/CardsTable.vue";
import Search from "@/components/Search.vue";
import {
  deleteVocabulary as deleteUserVocabulary,
  fetchUserVocabulary,
  updateName,
  updatePicture
} from "@/js/dictionaries.js";
import {fetchCards, addToVocabulary, resetProgress, removeCardFromVocabulary} from '@/js/cards.js';
import PictureEditor from "@/components/modal/PictureEditor.vue";
import RenameModal from "@/components/modal/RenameModal.vue";
import DeleteModal from "@/components/modal/DeleteModal.vue";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";
import DataState from "@/components/DataState.vue";

export default {
  components: {
    Search,
    CardsTable,
    PictureEditor,
    RenameModal,
    DeleteModal,
    ConfirmationModal,
    DataState
  },
  setup() {
    let router = useRouter();
    return {router}
  },
  props: ['vocabId'],
  data() {
    return {
      vocabulary: Object,
      cards: [],
      pictureLoaded: false,
      loadState: 'loading',
      vocabularyLoaded: false,
      cardsLoaded: false,
      loadErrorTitle: '',
      submitStates: {},
    }
  },
  methods: {
    onPictureLoad() {
      this.pictureLoaded = true;
    },
    onPictureError() {
      this.pictureLoaded = false;
    },
    async getVocabulary() {
      const response = await fetchUserVocabulary(this.vocabId);
      if (!response.ok) return false;
      this.vocabulary = await response.json();
      this.vocabularyLoaded = true;
      return true;
    },
    async getData() {
      const response = await fetchCards(this.vocabId);
      if (!response.ok) return false;
      this.cards = await response.json();
      this.cardsLoaded = true;
      return true;
    },
    async loadPage() {
      this.loadState = 'loading';
      this.vocabularyLoaded = false;
      this.cardsLoaded = false;
      this.vocabulary = {};
      this.cards = [];
      this.loadErrorTitle = '';

      const results = await Promise.allSettled([this.getVocabulary(), this.getData()]);
      const vocabularySucceeded = results[0].status === 'fulfilled' && results[0].value;
      const cardsSucceeded = results[1].status === 'fulfilled' && results[1].value;
      if (!vocabularySucceeded && !cardsSucceeded) {
        this.loadState = 'error';
      } else if (!vocabularySucceeded || !cardsSucceeded) {
        this.loadState = 'partial';
        this.loadErrorTitle = vocabularySucceeded
            ? 'Vocabulary cards could not be loaded'
            : 'Vocabulary details could not be loaded';
      } else {
        this.loadState = 'loaded';
      }
    },
    async handleAddToVocabulary(wordExplanation) {
      if (this.vocabularyContains(wordExplanation)) return false;
      try {
        const response = await addToVocabulary(this.vocabId, wordExplanation.wordId);
        if (!response.ok) return false;
        const itemAdded = await response.json();
        if (itemAdded.wordId) this.cards.push(itemAdded);
        return true;
      } catch {
        return false;
      }
    },
    async resetScore(card) {
      const wordId = card.wordId;
      if (this.submitStates[wordId]) return;
      this.submitStates[wordId] = 'resetting';
      try {
        const response = await resetProgress(this.vocabId, wordId);
        if (!response.ok) {
          throw new Error('Card progress could not be reset.');
        }
        card.score = 0;
        card.status = '';
      } finally {
        delete this.submitStates[wordId];
      }
    },
    requestResetScore(card) {
      this.$refs.confirmationModal.open({
        title: 'Reset card progress?',
        message: `Reset progress for “${card.lemma}”? Its score and learning status will be cleared.`,
        confirmLabel: 'Reset progress',
        pendingLabel: 'Resetting…',
        onConfirm: () => this.resetScore(card)
      });
    },
    async removeCard(card) {
      const wordId = card.wordId;
      if (this.submitStates[wordId]) return;
      this.submitStates[wordId] = 'removing';
      try {
        const response = await removeCardFromVocabulary(this.vocabId, wordId);
        if (!response.ok) {
          throw new Error('Card could not be removed from this vocabulary.');
        }
        const index = this.cards.findIndex(item => item.wordId === wordId);
        if (index !== -1) this.cards.splice(index, 1);
      } finally {
        delete this.submitStates[wordId];
      }
    },
    requestRemoveCard(card) {
      this.$refs.confirmationModal.open({
        title: 'Remove card?',
        message: `Remove “${card.lemma}” from this vocabulary?`,
        confirmLabel: 'Remove card',
        pendingLabel: 'Removing…',
        onConfirm: () => this.removeCard(card)
      });
    },
    vocabularyContains(wordExplanation) {
      return this.cards.some((item) => {
        return item.lemma === wordExplanation.lemma
            && item.explanation.partOfSpeech === wordExplanation.explanation.partOfSpeech
      });
    },
    editPicture() {
      this.$refs.pictureEditor.open();
    },
    openRenameModal() {
      this.$refs.renameModal.open();
    },
    openDeleteModal() {
      this.$refs.deleteModal.open();
    },
    async renameVocabulary(newName) {
      const response = await updateName(this.vocabId, newName);
      if (!response.ok) throw await this.responseError(response);
      this.vocabulary.name = newName;
    },
    async deleteVocabulary() {
      const response = await deleteUserVocabulary(this.vocabId);
      if (!response.ok) throw await this.responseError(response);
      await this.router.push({name: 'user-vocabularies'});
    },
    async savePicture(pictureUrl) {
      const response = await updatePicture(this.vocabId, pictureUrl);
      if (!response.ok) throw await this.responseError(response);
      this.vocabulary.pictureUrl = pictureUrl;
      this.pictureLoaded = false;
    },
    async removePicture() {
      const response = await updatePicture(this.vocabId, null, true);
      if (!response.ok) throw await this.responseError(response);
      this.vocabulary.pictureUrl = null;
      this.pictureLoaded = false;
    },
    async responseError(response) {
      let message = `Request failed (${response.status}).`;
      try {
        const body = await response.json();
        message = body.message || body.error || message;
      } catch { /* Keep the status message when the response has no JSON body. */ }
      const error = new Error(message);
      error.status = response.status;
      return error;
    },
  },
  watch: {
    vocabId() {
      this.loadPage();
    }
  },
  mounted() {
    this.loadPage();
  },
  computed: {
    viewOnly() {
      return this.vocabulary?.accessType !== 'OWN';
    },
    editAllowed() {
      return this.vocabulary?.accessType === 'OWN';
    },
    ids() {
      return this.cards.map(word => word.wordId);
    }
  }
};

</script>

<template>
  <div class="p-4 d-flex justify-content-start">
    <router-link :to="{name: 'user-vocabularies'}" class="btn btn-secondary" title="Back">Back</router-link>
  </div>
  <DataState v-if="loadState === 'loading'" state="loading" title="Loading vocabulary details and cards…" />
  <DataState v-else-if="loadState === 'error'" state="error" title="Vocabulary details and cards could not be loaded" />
  <template v-else>
  <DataState v-if="loadState === 'partial'" state="partial" :title="loadErrorTitle" />
  <div v-if="vocabularyLoaded" class="d-flex justify-content-between align-items-start px-4">
    <!-- vocabulary info -->
    <div class="vocabulary-card p-3 rounded w-75">
      <div class="d-flex align-items-center gap-3">
        <div class="vocabulary-picture">
          <img v-if="editAllowed && vocabulary.pictureUrl" v-show="pictureLoaded"
               :src="vocabulary.pictureUrl" @load="onPictureLoad" @error="onPictureError" alt="thumbnail">
          <div v-if="viewOnly || !vocabulary.pictureUrl || !pictureLoaded"
               class="vocabulary-picture-empty" aria-hidden="true">
            <i class="bi bi-image text-muted"></i>
          </div>
        </div>
        <div>
          <span class="vocabulary-name">{{ vocabulary?.name }}</span>
          <div class="text-muted">{{ vocabulary.wordsTotal }} words</div>
        </div>
      </div>
    </div>
    <!-- actions -->
    <div v-if="editAllowed" class="ms-auto">
      <button class="btn btn-light dropdown-toggle" type="button" data-bs-toggle="dropdown">
        Actions
      </button>
      <ul class="dropdown-menu dropdown-menu-end">
        <li>
          <button class="dropdown-item" type="button" @click="editPicture">
            {{ vocabulary.pictureUrl ? 'Edit picture' : 'Add picture' }}
          </button>
        </li>
        <li>
          <button class="dropdown-item" type="button" @click="openRenameModal">Rename</button>
        </li>
        <li>
          <button class="dropdown-item text-danger" type="button" @click="openDeleteModal">Delete</button>
        </li>
      </ul>
    </div>
  </div>

  <search class="p-4" v-if="vocabularyLoaded && !viewOnly" :on-add-to-vocabulary="handleAddToVocabulary" :vocab-word-ids="this.ids"/>
  <CardsTable v-if="cardsLoaded && cards.length" :cards="cards">
    <template #actions="{ row }">
      <div class="d-flex flex-column align-items-end">
        <div class="d-flex">
          <button class="btn btn-lg" @click="requestResetScore(row)" v-if="row.status === 'POSTPONED' || row.status === 'LEARNT'"
                  title="Reset score" :disabled="!!submitStates[row.wordId]">
            <i class="bi bi-arrow-repeat"></i>
          </button>
          <button class="btn btn-lg" @click="requestRemoveCard(row)" title="Remove" :disabled="!!submitStates[row.wordId]">
            <i class="bi bi-x-lg"></i>
          </button>
        </div>
      </div>
    </template>
  </CardsTable>
  <DataState v-else-if="cardsLoaded" state="empty" title="No vocabulary cards yet added" />
  </template>

  <PictureEditor ref="pictureEditor" :vocabulary-name="vocabulary.name || 'vocabulary'"
                 :current-picture-url="vocabulary.pictureUrl || ''"
                 :on-submit="savePicture" :on-remove="removePicture"/>
  <RenameModal v-if="editAllowed" ref="renameModal" modal-name="vocabulary"
               :current-name="vocabulary.name || ''" :on-submit="renameVocabulary"/>
  <DeleteModal v-if="editAllowed" ref="deleteModal" modal-name="vocabulary"
               :item-name="vocabulary.name || ''" :on-submit="deleteVocabulary"/>
  <ConfirmationModal ref="confirmationModal"/>

</template>

<style scoped>
.vocabulary-picture {
  position: relative;
  width: 56px;
  height: 56px;
  flex: 0 0 56px;
  overflow: hidden;
  border-radius: .375rem;
}

.vocabulary-picture img, .vocabulary-picture-empty {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.vocabulary-picture-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f1f3f5;
  font-size: 1.25rem;
}

.vocabulary-card {
  border-radius: .5rem;
  background: lightgrey;
}

.vocabulary-name {
  font-size: 1.25rem;
  font-weight: bold;
}
</style>
