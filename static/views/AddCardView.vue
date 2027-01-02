<script>
import {useRouter} from "vue-router";
import {addExplanation} from '@/js/explanations-api.js';
import ExplanationForm from "@/components/words/ExplanationForm.vue";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";
import DataState from "@/components/DataState.vue";
import {useAuth} from '@/js/auth-check.js';

export default {
  components: {
    ExplanationForm,
    ConfirmationModal,
    DataState
  },
  setup() {
    let router = useRouter();
    return {router, ...useAuth()}
  },
  props: {
    returnRoute: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      card: Object,
      submitState: 'ready',
      errorMessage: '',
      submittedWord: null
    }
  },
  computed: {
    parentContextValid() {
      if (!this.returnRoute || typeof this.returnRoute !== 'object') return false;
      try {
        return this.router.resolve(this.returnRoute).matched.length > 0;
      } catch {
        return false;
      }
    }
  },
  methods: {
    handleFormSubmit(requestModel) {
      if (!this.parentContextValid){
        return;
      }
      this.submittedWord = requestModel;
      this.$refs.confirmationModal.open({
        title: 'Add word explanation?',
        message: 'Create this word explanation and add it to the current collection?',
        confirmLabel: 'Add explanation',
        pendingLabel: 'Adding…',
        onConfirm: () => this.createLemma()
      });
    },
    async createLemma() {
      if (!this.parentContextValid) {
        return;
      }
      if (this.submitState === 'saving') {
        return;
      }
      this.submitState = 'saving';
      try {
        const response = await addExplanation(this.submittedWord);
        if (!response?.ok) {
          throw new Error('Word explanation could not be created.');
        }
        const created = await response.json();
        await this.returnToParent(created.wordId);
      } finally {
        this.submitState = 'ready';
      }
    },
    async returnToParent(wordId) {
      await this.router.push({
        ...this.returnRoute,
        query: {
          addWordId: wordId
        }
      });
    }
  },
};

</script>

<template>
  <div class="p-4 d-flex justify-content-start">
    <router-link v-if="parentContextValid" :to="returnRoute" class="btn btn-secondary" title="Back">Back</router-link>
    <button v-else type="button" class="btn btn-secondary" title="Back" @click="router.back()">Back</button>
  </div>
  <DataState v-if="!parentContextValid" state="error" title="Collection context is missing"
             message="Open this form from a collection so the new word can be attached to it."/>
  <ExplanationForm v-else-if="permissions?.includes('P_MANAGE_LEMMA')"
        :return-route="returnRoute"
        :pending="submitState === 'saving'"
        :error-message="errorMessage"
        @submit="handleFormSubmit"/>
  <div v-else class="alert alert-danger m-4" role="alert">You do not have permission to manage word explanations.</div>
  <ConfirmationModal ref="confirmationModal"/>
</template>

<style>
</style>
