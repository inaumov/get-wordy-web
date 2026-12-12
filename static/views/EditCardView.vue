<script>
import {useRouter} from "vue-router";
import {fetchExplanation, editExplanation} from '@/js/explanations-api.js';
import ExplanationForm from "@/components/words/ExplanationForm.vue";
import DataState from "@/components/DataState.vue";

export default {
  components: {
    ExplanationForm,
    DataState
  },
  setup() {
    let router = useRouter();
    return {router}
  },
  props: ['classId', 'vocabId', 'wordId'],
  data() {
    return {
      card: Object,
      loadState: 'loading',
      submitState: 'ready',
      errorMessage: ''
    }
  },
  methods: {
    async getData() {
      this.loadState = 'loading';
      this.errorMessage = '';
      try {
        const response = await fetchExplanation(this.vocabId, this.wordId);
        if (!response.ok) {
          this.loadState = 'error';
          this.errorMessage = 'Word explanation could not be loaded.';
          return;
        }
        this.card = {...await response.json()};
        this.loadState = 'loaded';
      } catch (error) {
        this.loadState = 'error';
        console.error('Failed to load word explanation:', error);
        this.errorMessage = 'Word explanation could not be loaded.';
      }
    },
    async handleFormEdit(requestModel) {
      if (this.submitState === 'saving') return;
      this.submitState = 'saving';
      this.errorMessage = '';
      try {
        requestModel.wordId = this.wordId;
        const response = await editExplanation(this.vocabId, requestModel);
        if (!response?.ok) {
          this.errorMessage = 'Word explanation could not be updated.';
          return;
        }
        await this.router.push({name: 'vocabulary', params: {classId: this.classId, vocabId: this.vocabId}});
      } catch {
        this.errorMessage = 'Word explanation could not be updated.';
      } finally {
        this.submitState = 'ready';
      }
    }
  },
  created() {
    this.getData()
  }
};

</script>

<template>
  <DataState v-if="loadState === 'loading'" state="loading" title="Loading word explanation…"/>
  <DataState v-else-if="loadState === 'error'" state="error" :title="errorMessage"/>
  <ExplanationForm v-else :model="this.card" :pending="submitState === 'saving'" :error-message="errorMessage" @submit="handleFormEdit"/>
</template>

<style>
</style>
