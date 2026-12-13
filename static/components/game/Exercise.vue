<script>
import {shuffle} from "@/js/utils.js";
import {saveProgress} from "@/js/cards.js";

export default {
  props: ['vocabId', 'cards'],
  data() {
    return {
      totalCards: 0,
      displayed: {
        wordId: '',
        explanation: {}
      },
      shuffledCards: [],
      nextIndex: 0,
      nextCardNumber: 1,
      canContinue: false,
      isExerciseDone: false,
      correctAnswers: [],
      appraisal: 'Good',
      savingProgress: false,
      progressError: ''
    }
  },
  methods: {
    init: function () {
      this.totalCards = this.cards.length;
      this.shuffleCards();
      this.displayed = this.shuffledCards[this.nextIndex];
      this.nextIndex++;
    },
    nextCard: function () {
      if (this.savingProgress) {
        return;
      }
      if (this.isFinish()) {
        this.finishExercise();
        return;
      }
      this.displayed = this.shuffledCards[this.nextIndex++];
      this.nextCardNumber++;
      this.canContinue = false;
    },
    shuffleCards() {
      this.shuffledCards = shuffle(this.cards);
    },
    preSaveAnswer(wordId) {
      // pre save word id
      if (this.correctAnswers.indexOf(wordId) === -1) {
        this.correctAnswers.push(wordId);
      }
    },
    getMissedWords() {
      return this.cards
          .filter(card => !this.correctAnswers.includes(card.wordId))
          .map(card => card.lemma);
    },
    getExerciseResult(name) {
      return {
        name,
        correct: this.correctAnswers.length,
        total: this.totalCards,
        missedWords: this.getMissedWords()
      };
    },
    highlightAnswer(isAnswerCorrect) {
      let icon = document.getElementById("answer-check-icon");
      if (isAnswerCorrect) {
        icon.className = "bi bi-check-square-fill";
        icon.style = "color:limegreen"; // green
      } else {
        icon.className = "bi bi-x-square-fill";
        icon.style = "color:crimson"; // red
      }
    },
    enableNextButton() {
      this.canContinue = true;
    },
    isFinish() {
      return this.nextIndex >= this.totalCards;
    },
    setAppraisalCaption() {
      if (this.correctAnswers.length === 0) {
        this.appraisal = 'Pity';
      } else if (this.correctAnswers.length === this.totalCards) {
        this.appraisal = 'Excellent';
      } else if (this.correctAnswers.length === this.totalCards - 1) {
        this.appraisal = 'Great';
      }
    },
    async finishExercise() {
      if (this.savingProgress) {
        return;
      }
      this.savingProgress = true;
      this.progressError = '';
      try {
        const response = await saveProgress(this.vocabId, this.correctAnswers);
        if (!response.ok) {
          this.progressError = 'Exercise progress could not be saved. Please try again.';
          return;
        }
        this.isExerciseDone = true;
        this.setAppraisalCaption();
      } catch {
        this.progressError = 'Exercise progress could not be saved. Please try again.';
      } finally {
        this.savingProgress = false;
      }
    },
  },
}
</script>
