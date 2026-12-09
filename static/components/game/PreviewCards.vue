<script>
import {fetchCardsForExercise} from "@/js/cards.js";
import DataState from "@/components/DataState.vue";

export default {
  components: {
    DataState
  },
  props: ['vocabId'],
  data() {
    return {
      cards: [],
      loadState: 'loading'
    }
  },
  methods: {
    async getData() {
      let limit = localStorage.getItem("cardsLimitExercise");
      if (limit) {
        limit = parseInt(limit);
      }
      try {
        const response = await fetchCardsForExercise(this.vocabId, limit);
        if (!response.ok) {
          this.loadState = 'error';
          return;
        }
        this.cards = await response.json();
        this.loadState = this.cards.length ? 'loaded' : 'empty';
      } catch (error) {
        this.loadState = 'error';
        console.error('Failed to load exercise cards:', error);
      }
    },
    start: function () {
      this.$emit("nextStep", 'MatchExercise', this.cards);
    }
  },
  mounted() {
    this.getData();
  }
}
</script>

<template>
  <DataState v-if="loadState === 'loading'" state="loading" title="Loading exercise cards…"/>
  <DataState v-else-if="loadState === 'error'" state="error" title="Exercise cards could not be loaded"/>
  <DataState v-else-if="loadState === 'empty'" state="empty" title="No exercise cards available"
             message="There are no cards available for this vocabulary"/>
  <div v-else class="container" id="game-cards-list">
    <p class="mb-4 text-center">
      Read carefully the following definitions and prepare yourself to exercise
    </p>
    <div class="row justify-content-md-center mb-4">
      <div class="col" v-for="card in cards">
        <div class="card">
          <div class="card-body">
            <h4 class="card-title">{{ card.lemma }}</h4>
            <p class="card-text">{{ card.explanation.meaning }}</p>
          </div>
        </div>
      </div>
    </div>
    <div class="col pb-5 text-center">
      <button type="button" class="btn btn-md btn-secondary text-white" v-on:click="start()">
        <i class="bi bi-arrow-right-square"></i> Start
      </button>
    </div>
  </div>
</template>

<style>

div#game-cards-list .card {
  background: rgba(255, 115, 0, 0.10);
}

</style>
