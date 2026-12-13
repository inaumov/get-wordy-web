<script>
import ShowResult from "@/components/game/ShowResults.vue";
import Exercise from "./Exercise.vue";
import {shuffle} from "@/js/utils.js"
import ShowResults from "@/components/game/ShowResults.vue";

export default {
  components: {ShowResults, ShowResult},
  extends: Exercise,
  data() {
    return {
      letters: [],
      answeredLetters: [],
    }
  },
  watch: {
    answeredLetters: {
      handler(inputLetters) {
        if (inputLetters.length === this.letters.length) {
          let clearedInput = inputLetters
              .join('')
              .replace('\xa0', ' ');
          let isAnswerCorrect = clearedInput === this.displayed.lemma;
          // pre save card id
          if (isAnswerCorrect) {
            let currentCardId = this.displayed['wordId'];
            this.preSaveAnswer(currentCardId);
          }
          this.highlightAnswer(isAnswerCorrect);
          this.enableNextButton();
        }
      },
      deep: true,
    },
  },
  methods: {
    next: function () {
      if (this.savingProgress) {
        return;
      }
      this.nextCard();
      this.prepareLetters();
      this.answeredLetters = [];
    },
    onClick: function (letter, index) {
      this.disableLetterBtn(index);
      this.answeredLetters.push(letter);
    },
    disableLetterBtn(index) {
      let button = document.getElementById("letterBtn_" + index);
      button.setAttribute('disabled', 'true');
    },
    prepareLetters() {
      let str = this.displayed['lemma'];
      const actualArr = [...str];
      let shuffledArr = [];
      do {
        shuffledArr = shuffle(str);
      } while (actualArr.every((val, index) => val === shuffledArr[index])); // double check if shuffled well
      // fix for UI display
      this.letters = shuffledArr
          .map((val) => val.replace(/\s/g, '\xa0'));
    },
    nextExercise: function () {
      this.$emit("nextStep", 'SpellingExercise', this.cards, this.getExerciseResult('Unscramble'));
    },
    finishSession: function () {
      this.$emit("nextStep", 'SessionResults', this.cards, this.getExerciseResult('Unscramble'));
    }
  },
  mounted() {
    this.init();
    this.prepareLetters();
  }
}
</script>

<template>
  <div class="container" id="unscramble-exercise" :key="displayed.wordId" v-if="!isExerciseDone">
    <p class="text-center mb-3">
      Exercise 2: Unscramble the word by selecting the letters in the correct sequence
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
    <div class="container text-center" id="unscramble-panel">
      <div class="row justify-content-md-center">
        <div class="col">
          <button class="btn btn-light btn-lg border border-warning mx-2" v-on:click="onClick(letter, index)"
                  v-for="(letter, index) in letters"
                  v-bind:id="`letterBtn_${index}`">
            {{ letter }}
          </button>
        </div>
      </div>
      <div class="row justify-content-md-center my-4">
        <div class="col">
          <p class="text-center fs-4" id="answer-output">
            {{ answeredLetters.join('') }}
          </p>
          <p class="text-center fs-4">
            <i id="answer-check-icon" class="bi bi-question-square"></i>
          </p>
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
      v-bind="{exerciseName: 'Unscramble', nextAction: {caption: 'Continue to Spelling', onAction: nextExercise}, finishAction: {caption: 'Finish', onAction: finishSession}, result: [appraisal, correctAnswers.length, totalCards]}"
      v-else-if="isExerciseDone"/>
</template>

<style scoped>

div#unscramble-exercise .card {
  background: rgba(255, 115, 0, 0.10);
}

div#unscramble-exercise button i {
  color: rgb(185, 87, 84)
}

</style>
