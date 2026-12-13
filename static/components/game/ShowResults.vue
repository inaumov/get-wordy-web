<script>

export default {
  props: ['exerciseName', 'finishAction', 'nextAction', 'result'],
}
</script>

<template>
  <section class="container pb-5" aria-labelledby="exercise-results-title">
    <div class="card mx-auto text-center" style="max-width: 36rem">
      <div class="card-body my-3">
        <h3 id="exercise-results-title" class="card-title mb-3">{{ exerciseName }} complete</h3>
        <p class="text-muted mb-1">{{ result[0] }}</p>
        <p class="display-5 mb-0">{{ result[1] }} <span class="text-muted">/ {{ result[2] }}</span></p>
        <p class="text-muted mb-4">correct answers</p>

        <div class="d-flex flex-wrap justify-content-center gap-2">
          <button type="button" class="btn btn-md btn-secondary text-white" v-on:click="nextAction.onAction()">
            <i class="bi bi-box-arrow-right"></i> {{ nextAction.caption }}
          </button>
          <button v-if="finishAction" type="button" class="btn btn-md btn-outline-secondary"
                  v-on:click="finishAction.onAction()">
            {{ finishAction.caption }}
          </button>
        </div>
      </div>
    </div>
  </section>
</template>
