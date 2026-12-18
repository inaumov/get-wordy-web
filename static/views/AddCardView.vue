<script>
import {useRouter} from "vue-router";
import {addExplanation} from '@/js/explanations-api.js';
import {addToVocabulary} from '@/js/classes-api.js';
import {addToTheme} from '@/js/themes-api.js';
import ExplanationForm from "@/components/words/ExplanationForm.vue";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";
import {useAuth} from '@/js/auth-check.js';

export default {
  components: {
    ExplanationForm,
    ConfirmationModal
  },
  setup() {
    let router = useRouter();
    return {router, ...useAuth()}
  },
  props: ['classId', 'vocabId', 'themeId', 'parentType', 'parentId'],
  data() {
    return {
      card: Object,
      submitState: 'ready',
      errorMessage: '',
      submittedWord: null,
      createdWordId: null
    }
  },
  computed: {
    returnRoute() {
      return this.parentType === 'theme'
          ? {name: 'theme-preview', params: {themeId: this.themeId}}
          : {name: 'vocabulary', params: {classId: this.classId, vocabId: this.vocabId}};
    }
  },
  methods: {
    handleFormSubmit(requestModel) {
      this.submittedWord = requestModel;
      this.$refs.confirmationModal.open({
        title: 'Add word explanation?',
        message: 'Create this word explanation and add it to the current collection?',
        confirmLabel: 'Add explanation',
        pendingLabel: 'Adding…',
        onConfirm: () => this.createAndAttachWord()
      });
    },
    async createAndAttachWord() {
      if (this.submitState === 'saving') return;
      this.submitState = 'saving';
      try {
        const parentId = Number(this.parentId);
        const validClassParent = this.parentType === 'class' && Number(this.classId) > 0 && Number(this.vocabId) > 0;
        const validThemeParent = this.parentType === 'theme' && Number(this.themeId) > 0;
        if (!Number.isInteger(parentId) || parentId <= 0 || (!validClassParent && !validThemeParent)) {
          throw new Error('A valid parent vocabulary is required to add a word.');
        }
        if (!this.createdWordId) {
          const response = await addExplanation(this.submittedWord);
          if (!response?.ok) throw new Error('Word explanation could not be created.');
          const created = await response.json();
          this.createdWordId = created.wordId;
        }
        const attached = this.parentType === 'class'
            ? await addToVocabulary(this.classId, this.vocabId, this.createdWordId)
            : await addToTheme(this.themeId, this.createdWordId);
        if (!attached.ok) throw new Error('The word was created globally, but could not be attached to this collection. Retry to try attaching the saved word.');
        await this.returnToParent();
      } finally {
        this.submitState = 'ready';
      }
    },
    async returnToParent() {
      if (this.parentType === 'class') {
        await this.router.push({name: 'vocabulary', params: {classId: this.classId, vocabId: this.vocabId}});
      } else {
        await this.router.push({name: 'theme-preview', params: {themeId: this.themeId}});
      }
    }
  },
};

</script>

<template>
  <ExplanationForm v-if="permissions?.includes('P_MANAGE_LEMMA')" :model="null" :return-route="returnRoute" :pending="submitState === 'saving'" :error-message="errorMessage" @submit="handleFormSubmit"/>
  <div v-else class="alert alert-danger m-4">You do not have permission to manage word explanations.</div>
  <ConfirmationModal ref="confirmationModal"/>
</template>

<style>
</style>
