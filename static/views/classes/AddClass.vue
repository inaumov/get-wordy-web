<script>
import {useRouter} from "vue-router";
import {createClass} from '@/js/classes-api.js';
import ClassInfoForm from "@/components/classes/ClassInfoForm.vue";

export default {
  components: {
    ClassInfoForm
  },
  setup() {
    let router = useRouter();
    return {router}
  },
  data() {
    return {
      classInfo: {
        name: '',
        format: '',
        scheduleType: 'NONE',
        timeSlots: [],
        endDate: '',
        notes: ''
      },
      submitState: 'ready',
      errorMessage: ''
    }
  },
  methods: {
    async onSubmit(classInfo) {
      if (this.submitState === 'saving') return;
      this.submitState = 'saving';
      this.errorMessage = '';
      try {
        const response = await createClass(classInfo);
        if (!response.ok) {
          this.errorMessage = 'Class could not be created.';
          return;
        }
        await this.router.push({name: 'day-classes'});
      } catch {
        this.errorMessage = 'Class could not be created.';
      } finally {
        this.submitState = 'ready';
      }
    }
  }
};

</script>

<template>
  <div class="p-4 d-flex justify-content-start">
    <router-link :to="{name: 'day-classes'}" class="btn btn-secondary" title="Back">Back</router-link>
  </div>
  <ClassInfoForm :classInfo="this.classInfo" :pending="submitState === 'saving'" :error-message="errorMessage" @classInfoSubmit="onSubmit"/>
</template>

<style>
</style>
