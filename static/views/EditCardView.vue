<script>
import {useRouter} from "vue-router";
import {fetchExplanation, editExplanation, deleteExplanation} from '@/js/explanations-api.js';
import {useAuth} from '@/js/auth-check.js';
import ExplanationForm from "@/components/words/ExplanationForm.vue";
import DataState from "@/components/DataState.vue";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";

export default {
  components: {
    ExplanationForm,
    DataState,
    ConfirmationModal
  },
  setup() {
    let router = useRouter();
    return {router, ...useAuth()}
  },
  props: {
    wordId: {
      type: [String, Number],
      required: true
    },
    returnRoute: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      card: Object,
      loadState: 'loading',
      submitState: 'ready',
      errorMessage: ''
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
    async getData() {
      this.loadState = 'loading';
      this.errorMessage = '';
      try {
        const response = await fetchExplanation(this.wordId);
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
    handleFormEdit(requestModel) {
      this.$refs.confirmationModal.open({
        title: 'Update word explanation?',
        message: 'Save these changes to the shared word explanation?',
        confirmLabel: 'Save changes',
        pendingLabel: 'Saving…',
        onConfirm: () => this.updateLemma(requestModel)
      });
    },
    async updateLemma(requestModel) {
      if (this.submitState === 'saving') {
        return;
      }
      this.submitState = 'saving';
      try {
        requestModel.wordId = this.wordId;
        const response = await editExplanation(this.wordId, requestModel);
        if (!response?.ok) {
          throw new Error('Word explanation could not be updated.');
        }
        await this.returnToParent();
      } finally {
        this.submitState = 'ready';
      }
    },
    async deleteWord() {
      this.$refs.confirmationModal.open({
        title: 'Delete globally?',
        message: 'This permanently deletes the word and its explanation globally. It may be shared by other collections, and those references may also be affected.',
        confirmLabel: 'Delete globally',
        pendingLabel: 'Deleting…',
        onConfirm: async () => {
          const response = await deleteExplanation(this.wordId);
          if (!response.ok) {
            throw new Error('Word explanation could not be deleted globally. Please try again.');
          }
          await this.returnToParent();
        }
      });
    },
    async returnToParent() {
      await this.router.push(this.returnRoute);
    }
  },
  created() {
    this.getData()
  }
};

</script>

<template>
  <div class="p-4 d-flex justify-content-start">
    <router-link v-if="parentContextValid" :to="returnRoute" class="btn btn-secondary" title="Back">Back</router-link>
    <button v-else type="button" class="btn btn-secondary" title="Back" @click="router.back()">Back</button>
  </div>
  <DataState v-if="!parentContextValid" state="error" title="Collection context is missing"
             message="Return to the collection and open the word from there."/>
  <DataState v-else-if="loadState === 'loading'" state="loading" title="Loading word explanation…"/>
  <DataState v-else-if="loadState === 'error'" state="error" :title="errorMessage"/>
  <ExplanationForm v-else-if="permissions?.includes('P_MANAGE_LEMMA')"
     :model="this.card"
     :pending="submitState === 'saving'"
     :error-message="errorMessage"
     :return-route="returnRoute"
     @submit="handleFormEdit">
         <button type="button" class="btn btn-outline-danger" :disabled="submitState === 'saving'" @click="deleteWord">
                <i class="bi bi-trash3 me-1" aria-hidden="true"></i>
                Delete globally
         </button>
  </ExplanationForm>
  <div v-else class="alert alert-danger m-4">You do not have permission to manage word explanations.</div>
  <ConfirmationModal ref="confirmationModal"/>
</template>

<style>
</style>
