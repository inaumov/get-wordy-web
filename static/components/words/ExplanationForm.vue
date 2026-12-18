<script>
import {textToArray} from '@/js/utils.js';

const PARTS_OF_SPEECH = [
  'noun',
  'pronoun',
  'verb',
  'adjective',
  'adverb',
  'phrasal verb',
  'phrase'
];

export default {
  name: 'ExplanationForm',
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
      parts: PARTS_OF_SPEECH
    };
  },
  computed: {
    isEditing() {
      return !!this.model;
    }
  },
  methods: {
    onSubmit(event) {
      const formData = new FormData(event.currentTarget);
      this.$emit('submit', {
        lemma: formData.get('lemma')?.trim(),
        transcription: formData.get('transcription')?.trim() || '',
        explanation: {
          partOfSpeech: formData.get('parts'),
          meaning: formData.get('meaning')?.trim(),
          inContext: textToArray(formData.get('sentences')),
          collocations: textToArray(formData.get('collocations'))
        }
      });
    }
  }
}
</script>

<template>
  <div class="container mt-4 mt-md-5 d-flex justify-content-center">
    <div class="w-100" style="max-width: 800px;">
      <form class="overflow-hidden" @submit.prevent="onSubmit">
        <!-- Header -->
        <div class="p-3 p-md-4">
          <h1 class="h4 mb-1">
            {{ isEditing ? 'Edit word explanation' : 'Add word explanation' }}
          </h1>
          <p class="text-body-secondary small mb-0">
            Add a word, its meaning and examples.
          </p>
        </div>
        <!-- Error message -->
        <div
          v-if="errorMessage"
          class="alert alert-danger m-3 mb-0"
          role="alert"
        >
          <i
            class="bi bi-exclamation-circle me-2"
            aria-hidden="true"
          ></i>
          {{ errorMessage }}
        </div>

        <!-- Word details -->
        <section
          class="p-3 p-md-4"
          aria-labelledby="word-details-heading"
        >
          <h2 id="word-details-heading" class="h5 mb-3">
            Word details
          </h2>

          <div class="row g-3">

            <div class="col-12 col-md-7">
              <label for="lemma" class="form-label">
                Word or phrase
                <span class="text-danger">*</span>
              </label>

              <input
                id="lemma"
                name="lemma"
                type="text"
                class="form-control"
                placeholder="e.g., take for granted"
                :value="model?.lemma || ''"
                autocomplete="off"
                required
              />
            </div>

            <div class="col-12 col-md-5">
              <label for="transcription" class="form-label">
                Transcription
                <span class="text-body-secondary small fw-normal">
                  Optional
                </span>
              </label>

              <input
                id="transcription"
                name="transcription"
                type="text"
                class="form-control"
                placeholder="/teɪk fər ˈɡræn.tɪd/"
                :value="model?.transcription || ''"
                autocomplete="off"
              />
            </div>
          </div>

          <!-- Part of speech -->
          <div
            class="mt-3"
            role="group"
            aria-labelledby="part-of-speech-label"
          >
            <span
              id="part-of-speech-label"
              class="form-label d-block"
            >
              Part of speech
              <span class="text-danger">*</span>
            </span>

            <div class="d-flex flex-wrap gap-2">

              <template v-for="part in parts" :key="part">
                <input
                  type="radio"
                  class="btn-check"
                  name="parts"
                  :id="`pos-${part.replace(/\\s+/g, '-')}`"
                  :value="part"
                  :checked="model?.explanation?.partOfSpeech === part"
                  required
                />
                <label class="part-pill" :for="`pos-${part.replace(/\\s+/g, '-')}`">
                  {{ part }}
                </label>
              </template>
            </div>
          </div>
        </section>

        <!-- Meaning -->
        <section class="p-3 p-md-4" aria-labelledby="meaning-heading">
          <h2 id="meaning-heading" class="h5 mb-3">
            Meaning
          </h2>

          <label for="meaning" class="form-label">
            Definition
            <span class="text-danger">*</span>
          </label>

          <textarea
            id="meaning"
            name="meaning"
            rows="3"
            class="form-control"
            placeholder="Enter the meaning in simple, clear language."
            :value="model?.explanation?.meaning || ''"
            required
          ></textarea>
        </section>

        <!-- Usage and examples -->
        <section class="p-3 p-md-4" aria-labelledby="usage-heading">
          <h2 id="usage-heading" class="h5 mb-1">
            Usage and examples
          </h2>

          <p class="text-body-secondary small mb-3">
            Optional details to help learners understand the word.
          </p>

          <!-- Collocations -->
          <div class="mb-3">
            <label for="collocations" class="form-label">
              Collocations
              <span class="text-body-secondary small fw-normal">
                Optional
              </span>
            </label>

            <div class="form-text mb-2">
              Common word combinations, one per line.
            </div>

            <textarea
              id="collocations"
              name="collocations"
              rows="3"
              class="form-control"
              placeholder="make a decision&#10;reach a consensus"
              :value="(model?.explanation?.collocations || []).join('\\n')"
            ></textarea>
          </div>

          <!-- Example sentences -->
          <div>
            <label for="sentences" class="form-label">
              Example sentences
              <span class="text-body-secondary small fw-normal">
                Optional
              </span>
            </label>

            <div class="form-text mb-2">
              One example per line.
            </div>

            <textarea
              id="sentences"
              name="sentences"
              rows="4"
              class="form-control"
              placeholder="She never took his help for granted."
              :value="(model?.explanation?.inContext || []).join('\\n')"
            ></textarea>
          </div>
        </section>

        <!-- Actions -->
        <div class="d-flex flex-column flex-sm-row justify-content-between align-items-stretch align-items-sm-center gap-2 p-3 p-md-4">
          <slot/>
          <div class="d-flex gap-2 ms-sm-auto">
            <router-link
              :to="returnRoute"
              class="btn btn-light border flex-fill flex-sm-grow-0"
            >
              Cancel
            </router-link>

            <button
              type="submit"
              class="btn btn-primary flex-fill flex-sm-grow-0"
              :disabled="pending"
            >
              <span
                v-if="pending"
                class="spinner-border spinner-border-sm me-2"
                aria-hidden="true"
              ></span>

              {{ pending ? 'Saving…' : (isEditing ? 'Save changes' : 'Add explanation') }}
            </button>
          </div>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.part-pill {
  padding: 0.3rem 0.75rem;
  border-radius: 999px;
  border: 1px solid var(--bs-border-color);
  background-color: var(--bs-tertiary-bg);
  color: var(--bs-secondary-color);
  font-size: 0.875rem;
  line-height: 1.4;
  text-transform: capitalize;
  cursor: pointer;
  user-select: none;
  transition:
    background-color 0.15s ease,
    border-color 0.15s ease,
    color 0.15s ease;
}

.part-pill:hover {
  background-color: var(--bs-secondary-bg);
  border-color: var(--bs-secondary-color);
  color: var(--bs-emphasis-color);
}

.btn-check:focus-visible + .part-pill {
  outline: 2px solid var(--bs-primary);
  outline-offset: 2px;
}

.btn-check:checked + .part-pill {
  background-color: var(--bs-emphasis-color);
  border-color: var(--bs-emphasis-color);
  color: var(--bs-body-bg);
}
</style>
