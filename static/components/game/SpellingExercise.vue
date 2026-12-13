<script>
import ShowResults from "@/components/game/ShowResults.vue";
import {shuffle} from "@/js/utils.js"
import Exercise from "./Exercise.vue";

export default {
  components: {ShowResults},
  extends: Exercise,
  data() {
    return {
      spellingExercise: {},
      answer: ''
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
        this.spellingExercise = this.getRandomSentence(this.displayed);
        this.answer = '';
      }
    },
    checkAnswer() {
      if (this.canContinue || this.savingProgress || !this.answer.trim()) {
        return;
      }
      const allAnswers = [this.displayed.lemma, this.spellingExercise['matchedWords']]
          .filter(Boolean)
          .map(answer => answer.trim());
      const isAnswerCorrect = allAnswers.includes(this.answer.trim());
      this.highlightAnswer(isAnswerCorrect);
      if (isAnswerCorrect) {
        this.preSaveAnswer(this.displayed.wordId);
      }
      this.enableNextButton();
    },
    getRandomSentence(card) {
      let arr = card['exerciseSentences'];
      if (arr.length > 0) {
        return shuffle(arr)[0];
      } else {
        return {}; // quick fix
      }
    },
    finish: function () {
      this.$emit("nextStep", 'SessionResults', this.cards, this.getExerciseResult('Spelling'));
    }
  },
  mounted() {
    this.init();
    this.spellingExercise = this.getRandomSentence(this.displayed);
  }
}
</script>

<template>
  <div class="container" id="spelling-exercise" :key="displayed.cardId" v-if="!isExerciseDone">
    <p class="text-center mb-3">
      Exercise 3: Write a missing word using proper grammar to complete the sentence
    </p>
    <div class="card mb-4">
      <div class="card-body">
        <p class="text-center mb-3 text-uppercase text-muted">
          Card {{ nextCardNumber }}
        </p>
        <p class="card-text text-center" style="font-size: larger">
          {{ spellingExercise['replacedSentence'] }}
        </p>
      </div>
    </div>
    <div class="container text-center" id="spelling-panel">
      <div class="row justify-content-md-center my-4">
        <div class="col">
          <input class="text-center fs-4 mb-4" id="answer-input" v-model="answer" autocomplete="off"
                 @keydown.enter.prevent="checkAnswer"
                 :disabled="canContinue || savingProgress"/>
          <div>
            <button type="button" class="btn btn-outline-secondary mb-3" @click="checkAnswer"
                    :disabled="canContinue || !answer.trim() || savingProgress">
              Check answer
            </button>
          </div>
          <div v-if="answerCorrect !== null" class="alert text-center"
               :class="answerCorrect ? 'alert-success' : 'alert-danger'" role="status">
            <span v-if="answerCorrect">Correct!</span>
            <span v-else>Not quite. The answer is <strong>{{ displayed.lemma }}</strong>.</span>
          </div>
        </div>
      </div>
    </div>
    <div class="col pb-5 text-center">
      <p v-if="progressError" class="text-danger" role="alert">{{ progressError }}</p>
      <button type="button" id="nextCardBtn" class="btn btn-md btn-secondary text-white" v-on:click="next()"
              :disabled="!canContinue || savingProgress">
        <i class="bi bi-arrow-right-square"></i> {{ savingProgress ? 'Saving…' : 'Continue' }}
      </button>
    </div>
  </div>
  <show-results
      v-bind="{exerciseName: 'Spelling', nextAction: {caption: 'Finish', onAction: finish}, result: [appraisal, correctAnswers.length, totalCards]}"
      v-else-if="isExerciseDone"/>
</template>

<style scoped>

div#spelling-exercise .card {
  background: rgba(255, 115, 0, 0.10);
}

div#spelling-exercise button i {
  color: rgb(185, 87, 84)
}

</style>
