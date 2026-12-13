<script>
import ShowResults from "@/components/game/ShowResults.vue";
import Exercise from "./Exercise.vue";
import {shuffle} from "@/js/utils.js";

export default {
  components: {ShowResults},
  extends: Exercise,
  data() {
    return {
      preparedMatches: [],
      answeredCardId: null
    }
  },
  methods: {
    next: function () {
      if (this.savingProgress) {
        return;
      }
      const currentCardIsFinal = this.isFinish();
      this.nextCard();
      if (!currentCardIsFinal) {
        this.answeredCardId = null;
        this.prepareMatches();
      }
    },
    onAnswered: function (answeredCardId) {
      if (this.savingProgress || this.answeredCardId !== null) {
        return;
      }
      let wordId = this.displayed['wordId'];
      const isAnswerCorrect = answeredCardId === wordId;
      this.answeredCardId = answeredCardId;
      this.highlightAnswer(isAnswerCorrect);
      if (isAnswerCorrect) {
        this.preSaveAnswer(wordId);
      }
      this.enableNextButton();
    },
    prepareMatches: function () {
      const arr = shuffle(this.cards);
      this.preparedMatches = arr.map(i => ({id: i.wordId, lemma: i.lemma}));
    },
    nextExercise: function () {
      this.$emit("nextStep", 'UnscrambleExercise', this.cards, this.getExerciseResult('Match'));
    },
    finishSession: function () {
      this.$emit("nextStep", 'SessionResults', this.cards, this.getExerciseResult('Match'));
    }
  },
  mounted() {
    this.init();
    this.prepareMatches()
  }
}
</script>

<template>
  <div class="container" id="match-exercise" :key="displayed['wordId']" v-if="!isExerciseDone">
    <p class="text-center mb-3">
      Exercise 1: Match each meaning with its corresponding word
    </p>
    <div class="card mb-4">
      <div class="card-body">
        <p class="text-center mb-3 text-uppercase text-muted">
          Card {{ nextCardNumber }}
        </p>
        <p class="card-text text-center" style="font-size: larger">
          {{ displayed.explanation['meaning'] }}
        </p>
      </div>
    </div>
    <div class="container text-center mb-4" id="answer-buttons">
      <div class="row justify-content-md-center">
        <div class="col" v-for="answer in preparedMatches">
          <button class="btn btn-md px-3" :class="answeredCardId === answer.id ? (answerCorrect ? 'btn-success' : 'btn-danger') : 'btn-outline-secondary'"
                  v-on:click="onAnswered(answer['id'])" :disabled="answeredCardId !== null || savingProgress">
            {{ answer['lemma'] }}
          </button>
        </div>
      </div>
    </div>
    <div v-if="answeredCardId !== null" class="alert text-center"
         :class="answerCorrect ? 'alert-success' : 'alert-danger'" role="status">
      <span v-if="answerCorrect">Correct!</span>
      <span v-else>Not quite. The correct answer is <strong>{{ displayed.lemma }}</strong>.</span>
    </div>
    <div class="col pb-5 text-center">
      <p v-if="progressError" class="text-danger" role="alert">{{ progressError }}</p>
      <button type="button" id="nextCardBtn" class="btn btn-md btn-secondary" v-on:click="next()"
              :disabled="!canContinue || savingProgress">
        <i class="bi bi-arrow-right-square"></i> {{ savingProgress ? 'Saving…' : 'Continue' }}
      </button>
    </div>
  </div>
  <show-results
      v-bind="{exerciseName: 'Match', nextAction: {caption: 'Continue to Unscramble', onAction: nextExercise}, finishAction: {caption: 'Finish', onAction: finishSession}, result: [appraisal, correctAnswers.length, totalCards]}"
      v-else-if="isExerciseDone"/>
</template>

<style scoped>

div#match-exercise .card {
  background: rgba(255, 115, 0, 0.10);
}

</style>
