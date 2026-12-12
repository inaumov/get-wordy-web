<script>
import {useRouter} from "vue-router";
import {addExplanation} from '@/js/explanations-api.js';
import ExplanationForm from "@/components/words/ExplanationForm.vue";

export default {
  components: {
    ExplanationForm
  },
  setup() {
    let router = useRouter();
    return {router}
  },
  props: ['classId', 'vocabId'],
  data() {
    return {
      card: Object,
      submitState: 'ready',
      errorMessage: ''
    }
  },
  methods: {
    async handleFormSubmit(requestModel) {
      if (this.submitState === 'saving') return;
      this.submitState = 'saving';
      this.errorMessage = '';
      try {
        const response = await addExplanation(this.vocabId, requestModel);
        if (!response?.ok) {
          this.errorMessage = 'Word explanation could not be created.';
          return;
        }
        await this.router.push({name: 'vocabulary', params: {classId: this.classId, vocabId: this.vocabId}});
      } catch {
        this.errorMessage = 'Word explanation could not be created.';
      } finally {
        this.submitState = 'ready';
      }
    }
  },
};

</script>

<template>
  <ExplanationForm :model="{}" :pending="submitState === 'saving'" :error-message="errorMessage" @submit="handleFormSubmit"/>
</template>

<style>
</style>
