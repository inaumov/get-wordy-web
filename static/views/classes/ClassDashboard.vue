<script>
import EditClass from "./EditClass.vue";
import Participants from "./Participants.vue";
import Vocabularies from "@/views/classes/ClassVocabularies.vue";
import {classActivation, deleteClass, getClass} from "@/js/classes-api.js";
import ClassInfoCard from "@/views/classes/ClassInfoCard.vue";
import {useRouter} from "vue-router";
import DataState from "@/components/DataState.vue";
import DeleteModal from "@/components/modal/DeleteModal.vue";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";

export default {
  props: ['classId', 'day'],
  name: "ClassDashboard",
  components: {
    ClassInfoCard,
    Vocabularies,
    EditClass,
    Participants,
    DataState,
    DeleteModal,
    ConfirmationModal
  },
  setup() {
    let router = useRouter();
    return {router}
  },
  data() {
    return {
      isEditMode: false,
      loadState: 'loading',
      submitState: 'ready',
      classInfo: {
        participants: []
      }
    }
  },
  methods: {
    async getData(showLoading = true) {
      if (showLoading) this.loadState = 'loading';
      try {
        const response = await getClass(this.classId);
        if (!response.ok) {
          if (showLoading) this.loadState = 'error';
          return;
        }
        this.classInfo = await response.json();
        this.loadState = 'loaded';
      } catch (error) {
        if (showLoading) this.loadState = 'error';
        console.error('Failed to load class details:', error);
      }
    },
    showEditForm() {
      this.isEditMode = true;
    },
    hideEditForm() {
      this.isEditMode = false;
    },
    requestActivation() {
      const active = !this.classInfo.isActive;
      const action = active ? 'enable' : 'disable';
      this.$refs.confirmationModal.open({
        title: `${active ? 'Enable' : 'Disable'} class?`,
        message: `Are you sure you want to ${action} the class “${this.classInfo.name}”?`,
        confirmLabel: `${active ? 'Enable' : 'Disable'} class`,
        pendingLabel: `${active ? 'Enabling' : 'Disabling'}…`,
        onConfirm: () => this.onActivation(active)
      });
    },
    async onActivation(active) {
      if (this.submitState !== 'ready') return;
      this.submitState = 'activating';
      try {
        const response = await classActivation(this.classId, active);
        if (!response.ok) {
          throw new Error('Class activation could not be updated.');
        }
        await this.getData(false); // reload because of schedule reset
      } finally {
        this.submitState = 'ready';
      }
    },
    openDeleteModal() {
      this.$refs.deleteModal.open();
    },
    async onDelete() {
      if (this.submitState !== 'ready') return;
      this.submitState = 'deleting';
      try {
        const response = await deleteClass(this.classId);
        if (!response.ok) throw new Error('Class could not be deleted.');
        await this.navigateToClasses();
      } finally {
        this.submitState = 'ready';
      }
    },
    navigateToClasses() {
      return this.router.push({
        name: 'day-classes',
        params: {day: this.day}
      });
    },
  },
  mounted() {
    this.getData()
  }
};
</script>

<template>
  <div v-if="!this.isEditMode" class="p-4 d-flex justify-content-start">
    <router-link :to="{name: 'day-classes', params: {day: this.day}}" class="btn btn-secondary" title="Back">
      Back
    </router-link>
  </div>
  <div v-else class="px-4 d-flex justify-content-start">
    <button @click="hideEditForm" class="btn btn-secondary" title="Back">Back</button>
  </div>
  <DataState v-if="loadState === 'loading'" state="loading" title="Loading class details…"/>
  <DataState v-else-if="loadState === 'error'" state="error" title="Class details could not be loaded"/>

  <ClassInfoCard v-else-if="!isEditMode && loadState === 'loaded'" :class-info="this.classInfo" class="px-4"
                 :pending="submitState !== 'ready'"
                 @edit="showEditForm"
                 @activation="requestActivation"
                 @delete="openDeleteModal"
  />
  <p v-if="submitState !== 'ready'" class="text-muted mx-4" role="status">
    {{ submitState === 'activating' ? 'Updating class status…' : 'Deleting class…' }}
  </p>
  <div v-if="!this.isEditMode" class="container-fluid p-4">
    <!-- page content -->
    <div class="row g-4">
      <!-- left column: ~70% space -->
      <Vocabularies class="col-md-8" v-bind="{ classId: this.classId }"/>
      <!-- right column: ~30% space -->
      <Participants v-if="classInfo && classInfo.participants"
                    class="col-md-4"
                    v-bind="{ classInfo }"/>
    </div>
  </div>
  <EditClass v-if="this.isEditMode"
             v-bind="{classInfo: this.classInfo}"
             @success="isEditMode = false"
  />
  <DeleteModal ref="deleteModal" modal-name="class" :item-name="classInfo.name || 'class'"
               :on-submit="onDelete"/>
  <ConfirmationModal ref="confirmationModal"/>
</template>

<style scoped>

</style>
