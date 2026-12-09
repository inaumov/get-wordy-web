<script>
import ExplanationForm from "@/components/words/ExplanationForm.vue";

import {fetchExplanation, editExplanation} from '@/js/explanations-api.js';
import {textToArray} from '@/js/utils.js';
import DataState from "@/components/DataState.vue";

export default {
  components: {
    ExplanationForm,
    DataState
  },
  props: ['vocabId', 'wordId'],
  data() {
    return {
      card: {},
      loadState: 'loading'
    }
  },
  methods: {
    async getData() {
      this.loadState = 'loading';
      try {
        const response = await fetchExplanation(this.vocabId, this.wordId);
        if (!response.ok) {
          this.loadState = 'error';
          return;
        }
        this.card = {...await response.json()};
        this.loadState = 'loaded';
      } catch (error) {
        this.loadState = 'error';
        console.error('Failed to load word explanation:', error);
      }
    },
    handleFormEdit: function () {
      let form = document.getElementById('word-explanation-form');
      let formData = new FormData(form);

      let requestModel = {
        wordId: this.wordId,
        lemma: formData.get('word'),
        transcription: formData.get('transcription'),
        explanation: {
          partOfSpeech: formData.get('parts'),
          meaning: formData.get('meaning'),
          inContext: textToArray(formData.get('sentences')),
          collocations: textToArray(formData.get('collocations'))
        }
      };
      editExplanation(this.vocabId, requestModel);
    }
  },
  created() {
    this.getData()
  }
};

</script>

<template>
  <DataState v-if="loadState === 'loading'" state="loading" title="Loading word explanation…"/>
  <DataState v-else-if="loadState === 'error'" state="error" title="Word explanation could not be loaded"/>
  <ExplanationForm v-else :model="this.card" :onSubmit="handleFormEdit"/>
</template>

<style>
</style>
