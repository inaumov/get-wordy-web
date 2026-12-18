<script>
import {textToArray} from '@/js/utils.js';

export default {
  name: "ExplanationForm",
  props: {
    model: Object,
    returnRoute: {
      type: Object,
      default: () => ({name: 'vocabulary'})
    },
    pending: {
      type: Boolean,
      default: false
    },
    errorMessage: {
      type: String,
      default: ''
    }
  },
  emits: ['submit'],
  data() {
    return {
      parts: ["noun", "pronoun", "verb", "adjective", "adverb", "phrasal verb", "phrase"],
      config: {
        editForm: {
          formHeader: "Edit Explanation",
          btnName: "Update"
        },
        addForm: {
          formHeader: "Add Explanation",
          btnName: "Submit"
        }
      }
    };
  },
  computed: {
    labels() {
      return !!this.model ? this.config.editForm : this.config.addForm; // true if editing an existing entry
    },
  },
  methods: {
    onSubmit(event) {
      const formData = new FormData(event.currentTarget);
      this.$emit('submit', {
        lemma: formData.get('lemma'),
        transcription: formData.get('transcription'),
        explanation: {
          partOfSpeech: formData.get('parts'),
          meaning: formData.get('meaning'),
          inContext: textToArray(formData.get('sentences')),
          collocations: textToArray(formData.get('collocations'))
        }
      });
    }
  }
}
</script>

<template>
  <div class="p-4 d-flex justify-content-start">
    <router-link :to="returnRoute" class="btn btn-secondary" title="Back">Back</router-link>
  </div>
  <div class="container p-4 d-flex justify-content-center">
    <div class="w-100" style="max-width: 960px;">
      <h2 class="mb-4">{{ labels.formHeader }}</h2>
      <form @submit.prevent="onSubmit">
        <div v-if="errorMessage" class="alert alert-danger" role="alert">{{ errorMessage }}</div>
        <!-- First row: lemma and Part of Speech -->
        <section class="form-section">
          <h3>Word details</h3>
          <div class="row g-3 mb-3">
            <div class="col-12 col-md-6">
              <label for="lemma" class="form-label">Word or a phrase<i>*</i></label>
              <input
                  type="text"
                  class="form-control"
                  name="lemma"
                  id="lemma"
                  :value="model?.lemma || ''"
                  autocomplete="off"
                  required
              />
            </div>
            <div class="col-12 col-md-6">
              <label class="form-label">Part of Speech<i>*</i></label>
              <div id="radioGrp" class="d-flex flex-wrap">
                <div
                    v-for="(part, index) in parts"
                    :key="index"
                    class="form-check form-check-inline"
                >
                  <input
                      type="radio"
                      class="form-check-input"
                      :value="part"
                      :id="part"
                      name="parts"
                      :checked="model?.explanation?.partOfSpeech === part"
                      required
                  />
                  <label
                      class="form-check-label"
                      :for="part"
                      style="text-transform: capitalize;"
                  >
                    {{ part }}
                  </label>
                </div>
              </div>
            </div>
          </div>
          <!-- Second row: Transcription -->
          <div class="row mb-3">
            <div class="col-12">
              <label for="transcription" class="form-label">Transcription</label>
              <input
                  type="text"
                  class="form-control"
                  name="transcription"
                  id="transcription"
                  :value="model?.transcription || ''"
                  autocomplete="off"
              />
              <small class="form-text text-muted">Provide the phonetic transcription if applicable.</small>
            </div>
          </div>
        </section>

        <section class="form-section">
          <h3>Meaning</h3>
          <div class="row mb-3">
            <div class="col-12">
              <label for="meaning" class="form-label">Meaning<i>*</i></label>
              <input
                  type="text"
                  class="form-control"
                  name="meaning"
                  id="meaning"
                  :value="model?.explanation?.meaning || ''"
                  autocomplete="off"
                  required
              />
              <small class="form-text text-muted">Provide the most relevant meaning.</small>
            </div>
          </div>
        </section>

        <section class="form-section">
          <h3>Usage and context</h3>
          <!-- Fourth row: Collocations -->
          <div class="row mb-3">
            <div class="col-12">
              <label for="collocations" class="form-label">Collocations</label>
              <textarea
                  class="form-control"
                  rows="3"
                  id="collocations"
                  name="collocations"
                  :value="(model?.explanation?.collocations || []).join('\n')"
                  autocomplete="off">
            </textarea>
              <small class="form-text text-muted">Enter one collocation per line (e.g., "make a decision").</small>
            </div>
          </div>

          <!-- Fifth row: Usage in Context -->
          <div class="row mb-3">
            <div class="col-12">
              <label for="sentences" class="form-label">
                Usage in Context
              </label>
              <textarea
                  class="form-control"
                  rows="5"
                  id="sentences"
                  name="sentences"
                  :value="(model?.explanation?.inContext || []).join('\n')"
                  autocomplete="off">
            </textarea>
              <small class="form-text text-muted">Provide example sentences, one per line, for clarity.</small>
            </div>
          </div>
        </section>

        <!-- Submit Button -->
        <div class="row py-4">
          <div class="d-flex justify-content-end gap-2">
            <slot></slot>
            <router-link :to="returnRoute" class="btn btn-secondary" title="Back">Cancel</router-link>
            <button type="submit" class="btn btn-primary" :disabled="pending">
              {{ pending ? 'Saving…' : labels.btnName }}
            </button>
          </div>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.form-section {
  margin-bottom: 1.5rem;
  padding: 1.25rem;
  border: 1px solid #dee2e6;
  border-radius: 0.5rem;
}

.form-section h3 {
  margin-bottom: 1rem;
  font-size: 1.1rem;
}
</style>
