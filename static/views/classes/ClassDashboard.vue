<script>
import EditClass from "./EditClass.vue";
import Participants from "./Participants.vue";
import Vocabularies from "@/views/classes/ClassVocabularies.vue";
import {classActivation, deleteClass, getClass} from "@/js/classes-api.js";
import ClassInfoCard from "@/views/classes/ClassInfoCard.vue";
import {useRouter} from "vue-router";
import DataState from "@/components/DataState.vue";

export default {
  props: ['classId', 'day'],
  name: "ClassDetails",
  components: {
    ClassInfoCard,
    Vocabularies,
    EditClass,
    Participants,
    DataState
  },
  setup() {
    let router = useRouter();
    return {router}
  },
  data() {
    return {
      isEditMode: false,
      loadState: 'loading',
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
    async onActivation() {
      let active = !this.classInfo.isActive;
      const response = await classActivation(this.classId, active);
      if (response.ok) {
        await this.getData(false) // reload because of schedule reset
      }
      if (!response.ok) {
        const err = await response.json();
        console.log("Failed to send class activation request", err)
      }
    },
    async onDelete() {
      const response = await deleteClass(this.classId);
      if (response.ok) {
        this.navigateToClasses();
      }
      if (!response.ok) {
        const err = await response.json();
        console.log("Failed to delete a class", err)
      }
    },
    navigateToClasses() {
      this.router.push({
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
                 @edit="showEditForm"
                 @activation="onActivation"
                 @delete="onDelete"
  />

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
</template>

<style scoped>

</style>
