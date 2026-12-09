<script>
import {getSharedVocabulary, getSharedVocabularyCards} from "@/js/shared-vocabs-api.js";
import {toReadableStatus} from "@/js/utils.js";
import DataState from "@/components/DataState.vue";

export default {
  components: {
    DataState
  },
  props: ['classId', 'vocabId'],
  data() {
    return {
      vocabulary: {},
      cards: [],
      isAddedToFavorite: false,
      loadState: 'loading',
      vocabularyLoaded: false,
      cardsLoaded: false,
      loadErrorTitle: '',
    }
  },
  methods: {
    toReadableStatus,
    async getVocabulary() {
      const response = await getSharedVocabulary(this.classId, this.vocabId);
      if (!response.ok) return false;
      this.vocabulary = await response.json();
      this.vocabularyLoaded = true;
      return true;
    },
    async loadCards() {
      const response = await getSharedVocabularyCards(this.classId, this.vocabId);
      if (!response.ok) return false;
      this.cards = await response.json();
      this.cardsLoaded = true;
      return true;
    },
    remove(item) {
      this.$emit('remove-fav', item);
      this.isAddedToFavorite = false;
    },
    add(item) {
      this.$emit('add-to-fav', item);
      this.isAddedToFavorite = true;
    },
  },
  async mounted() {
    const results = await Promise.allSettled([this.getVocabulary(), this.loadCards()]);
    const vocabularySucceeded = results[0].status === 'fulfilled' && results[0].value;
    const cardsSucceeded = results[1].status === 'fulfilled' && results[1].value;
    if (!vocabularySucceeded && !cardsSucceeded) {
      this.loadState = 'error';
    } else if (!vocabularySucceeded || !cardsSucceeded) {
      this.loadState = 'partial';
      this.loadErrorTitle = vocabularySucceeded
          ? 'Shared vocabulary cards could not be loaded'
          : 'Shared vocabulary details could not be loaded';
    } else {
      this.loadState = this.cards.length ? 'loaded' : 'empty';
    }
  }
};
</script>

<template>
  <div class="p-4 d-flex justify-content-start">
    <router-link :to="{name: 'user-vocabularies'}" class="btn btn-secondary" title="Back">Back</router-link>
  </div>

  <DataState v-if="cardsLoaded && cards.length === 0" state="empty" title="No words in this vocabulary" message="This shared vocabulary does not contain any cards" />
  <DataState v-if="loadState === 'loading'" state="loading" title="Loading shared vocabulary…" />
  <DataState v-else-if="loadState === 'error'" state="error" title="Shared vocabulary could not be loaded" />

  <template v-else-if="loadState === 'loaded' || loadState === 'partial'">
    <div class="p-4">
    <DataState v-if="loadState === 'partial'" state="partial" :title="loadErrorTitle" />
    <div v-if="loadState === 'loaded' || loadState === 'partial'" class="word-list">
      <h4 v-if="vocabularyLoaded" class="pb-4" style="vertical-align: middle;">{{vocabulary.name}}</h4>

      <div class="row">
        <div class="col">
          <div class="d-flex flex-column align-items-end">
            <button class="btn btn-lg" v-on:click="window.print()" title="Download word sheet">
              <i class="bi bi-filetype-pdf"></i>
            </button>
          </div>
        </div>
      </div>

      <p v-if="vocabularyLoaded" class="text-end fw-light">Words total: {{vocabulary.wordsTotal}}</p>
      <div v-for="item in cards" :key="item.wordId" class="word-card">
        <div class="word-info">
          <p><strong>Word:</strong> {{ item.lemma }} ({{ item.explanation.partOfSpeech }})</p>
          <p><strong>Status:</strong> {{ toReadableStatus(item.status) }} </p>
          <p><strong>Score:</strong> {{ item.score }}</p>
          <p><strong>Transcription:</strong> {{ item.transcription }}</p>
          <p><strong>Meaning:</strong> {{ item.explanation.meaning }}</p>
          <div v-if="item.explanation?.inContext" class="sentences">
            <strong>In Context:</strong>
            <ul>
              <li v-for="(sentence, index) in item.explanation.inContext" :key="index">
                {{ sentence }}
              </li>
            </ul>
          </div>
          <div v-if="item.explanation?.collocations" class="collocations">
            <strong>Collocations:</strong>
            <ul>
              <li v-for="(collocation, index) in item.explanation.collocations" :key="index">
                {{ collocation }}
              </li>
            </ul>
          </div>
        </div>
        <div class="actions">
          <button v-if="isAddedToFavorite" class="btn btn-lg remove-btn" @click="remove(item)" title="Remove from favorite words">
            <i class="bi bi-star-fill"></i>
          </button>
          <button v-else class="btn btn-lg add-btn" @click="add(item)" title="Add to favorite words">
            <i class="bi bi-star"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
  </template>
</template>

<style scoped>
.word-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.word-card {
  border: 1px solid #ddd;
  padding: 1rem;
  border-radius: 8px;
  background-color: #f9f9f9;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.word-info {
  margin-bottom: 1rem;
}

.sentences ul {
  list-style-type: disc;
  padding-left: 1.5rem;
  margin: 0.5rem 0;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 0.5rem;
  margin-top: auto; /* ensures actions stay at the bottom */
}

.actions .btn {
  padding: 0 5px !important;
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
  transition: color 0.3s, background-color 0.3s; /* smooth hover effects */
}

.actions .btn:hover {
  background: none;
}
</style>
