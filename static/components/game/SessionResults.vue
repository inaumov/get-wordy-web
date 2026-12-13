<script>
export default {
  name: 'SessionResults',
  props: ['results'],
  computed: {
    correctAnswers() {
      return this.results.reduce((total, result) => total + result.correct, 0);
    },
    totalAnswers() {
      return this.results.reduce((total, result) => total + result.total, 0);
    },
    missedWords() {
      const words = this.results.reduce((allWords, result) => {
        return allWords.concat(result.missedWords || []);
      }, []);
      return [...new Set(words)].sort((left, right) => left.localeCompare(right));
    }
  },
  methods: {
    restart() {
      this.$emit('restart');
    }
  }
}
</script>

<template>
  <section class="container pb-5" aria-labelledby="session-results-title">
    <div class="card mx-auto" style="max-width: 36rem">
      <div class="card-body text-center my-3">
        <h3 id="session-results-title" class="card-title mb-3">Practice complete!</h3>
        <div class="mb-4">
          <p class="display-5 mb-0">{{ correctAnswers }} <span class="text-muted">/ {{ totalAnswers }}</span></p>
          <p class="text-muted mb-0">correct answers across the session</p>
        </div>

        <div class="row g-2">
          <div v-for="result in results" :key="result.name" class="col-12 col-sm-4">
            <div class="border rounded h-100 p-3">
              <h4 class="h6 fw-normal text-muted mb-2">{{ result.name }}</h4>
              <p class="fs-4 fw-semibold mb-0">{{ result.correct }} / {{ result.total }}</p>
            </div>
          </div>
        </div>

        <div v-if="missedWords.length" class="text-center my-4">
          <h4 class="h6">Words to revisit</h4>
          <div class="d-flex flex-wrap justify-content-center gap-2">
            <span v-for="word in missedWords" :key="word" class="badge bg-light text-dark border fs-6 fw-normal">
              {{ word }}
            </span>
          </div>
        </div>
        <p v-else class="mb-4">You got every word right across all three exercises.</p>

        <div class="d-flex flex-wrap justify-content-center gap-2">
          <button type="button" class="btn btn-secondary text-white" @click="restart">
            <i class="bi bi-arrow-repeat"></i> Practice again
          </button>
          <router-link :to="{name: 'user-vocabularies'}" class="btn btn-outline-secondary">
            Finish
          </router-link>
        </div>
      </div>
    </div>
  </section>
</template>
