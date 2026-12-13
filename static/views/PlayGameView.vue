<script>
import PreviewCards from "@/components/game/PreviewCards.vue";
import MatchExercise from "@/components/game/MatchExercise.vue";
import UnscrambleExercise from "@/components/game/UnscrambleExercise.vue";
import SpellingExercise from "@/components/game/SpellingExercise.vue";
import SessionResults from "@/components/game/SessionResults.vue";
import {fetchUserVocabulary} from "@/js/dictionaries.js";
import {getSharedVocabulary} from "@/js/shared-vocabs-api.js";
import DataState from "@/components/DataState.vue";

export default {
  components: {
    PreviewCards,
    MatchExercise,
    UnscrambleExercise,
    SpellingExercise,
    SessionResults,
    DataState
  },
  props: ['classId', 'vocabId'],
  data() {
    return {
      currentComponent: 'PreviewCards',
      vocabulary: {},
      cards: [],
      exerciseResults: [],
      loadState: 'loading'
    }
  },
  methods: {
    nextStep(component, cards, exerciseResult) {
      if (exerciseResult) {
        this.exerciseResults.push(exerciseResult);
      }
      this.currentComponent = component;
      this.cards = cards;
    },
    restartGame() {
      this.exerciseResults = [];
      this.currentComponent = 'PreviewCards';
    },
    async getVocabulary() {
      if (this.classId) {
        const response = await getSharedVocabulary(this.classId, this.vocabId);
        if (!response.ok) return false;
        this.vocabulary = await response.json();
      } else {
        const response = await fetchUserVocabulary(this.vocabId);
        if (!response.ok) return false;
        this.vocabulary = await response.json();
      }
      return true;
    }
  },
  async mounted() {
    try {
      this.loadState = await this.getVocabulary() ? 'loaded' : 'error';
    } catch (error) {
      this.loadState = 'error';
      console.error('Failed to load vocabulary details:', error);
    }
    console.log(`${this.currentComponent} mounted. vocabId: ${this.vocabId}, vocabName: ${this.vocabulary.name}`);
  }
}

</script>

<template>
  <div class="p-4 d-flex justify-content-start">
    <router-link :to="{name: 'user-vocabularies'}" class="btn btn-secondary" title="Back">Back</router-link>
  </div>
  <DataState v-if="loadState === 'loading'" state="loading" title="Loading vocabulary details…" />
  <DataState v-else-if="loadState === 'error'" state="error" title="Vocabulary details could not be loaded" />
  <template v-else>
    <h4 class="p-4">{{ this.vocabulary.name }}</h4>
    <component class="p-4" :is="currentComponent" @nextStep="nextStep" @restart="restartGame"
               v-bind="{vocabId: this.vocabId, cards: this.cards, results: this.exerciseResults}">
    </component>
  </template>

</template>
