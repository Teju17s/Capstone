<!-- <template>
  <div style="width:420px;border-radius:10px;padding:16px;background:#fff;box-shadow:0 2px 8px rgba(0,0,0,0.08)">
    <h3>Book FD</h3>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px">
      <div v-for="scheme in schemes" :key="scheme.name" @click="selectScheme(scheme)" :style="cardStyle(scheme)">
        <strong>{{scheme.name}}</strong>
        <div style="font-size:12px">{{scheme.rate}}% p.a.</div>
        <div style="font-size:12px">Tenure: {{scheme.min}} - {{scheme.max}} months</div>
      </div>
    </div>
    <div v-if="selected">
      <div style="margin-bottom:8px">Enter investment amount</div>
      <input v-model.number="amount" type="number" min="1000" style="width:100%;padding:8px;border:1px solid #ddd;border-radius:6px"/>
      <div style="margin-top:8px">Select tenure</div>
      <select v-model.number="tenure" style="width:100%;padding:8px;border-radius:6px;border:1px solid #ddd">
        <option v-for="m in tenures" :value="m">{{m}} months</option>
      </select>
      <div style="margin-top:12px;background:#f3fdf3;padding:12px;border-radius:6px">
        <div><strong>Returns</strong></div>
        <div>Maturity Value: ₹{{maturityValue}}</div>
        <div>Interest Rate: {{selected.rate}}% p.a.</div>
        <div>Total Interest: ₹{{totalInterest}}</div>
      </div>
      <button @click="submit" style="margin-top:10px;padding:10px 16px;background:#1976d2;color:#fff;border:none;border-radius:8px">Submit</button>
    </div>
  </div>
</template>
<script>
import { bookFd } from '../api/fd'
export default {
  data(){ return {
    schemes:[
      {name:'Regular Saver', rate:6.5, min:3, max:6},
      {name:'Premium Saver', rate:7.0, min:6, max:9},
      {name:'Longterm Growth', rate:7.5, min:9, max:12},
      {name:'Tax Saver', rate:7.2, min:12, max:24}
    ],
    selected:null,
    amount:10000,
    tenure:null
  }},
  computed:{
    tenures(){ if(!this.selected) return []; let arr=[]; for(let m=this.selected.min;m<=this.selected.max;m++){arr.push(m);} return arr },
    totalInterest(){ if(!this.selected) return 0; let r=this.selected.rate/100; let t=this.tenure?this.tenure:0; let interest = (this.amount * r * t)/12; return Math.round(interest); },
    maturityValue(){ return this.amount + this.totalInterest }
  },
  methods:{
    selectScheme(s){ this.selected = s; this.tenure = s.min },
    cardStyle(s){ return {padding:'12px',borderRadius:'8px',border:this.selected===s?'2px solid #1976d2':'1px solid #eee',cursor:'pointer',background:'#fff'} },
    submit(){ if(this.amount<1000){alert('min 1000');return} const payload={userId:1,amount:this.amount,scheme:this.selected.name,tenureMonths:this.tenure}; bookFd(payload).then(()=>{ alert('FD booked'); this.$emit('booked'); }).catch(e=>{ alert('error booking'); console.error(e) }) }
  }
}
</script> -->







<template>
  <div style="width:420px;border-radius:10px;padding:16px;background:#fff;box-shadow:0 2px 8px rgba(0,0,0,0.08); margin: 0 auto;">
    <h3>Book FD</h3>

    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px">
      <div
        v-for="scheme in schemes"
        :key="scheme.name"
        @click="selectScheme(scheme)"
        :style="cardStyle(scheme)"
      >
        <strong>{{ scheme.name }}</strong>
        <div style="font-size:12px">{{ scheme.rate }}% p.a.</div>
        <div style="font-size:12px">Tenure: {{ scheme.min }} - {{ scheme.max }} months</div>
      </div>
    </div>

    <div v-if="selected">
      <div style="margin-bottom:8px">Enter investment amount</div>
      <input
        v-model.number="amount"
        type="number"
        min="1000"
        style="width:100%;padding:8px;border:1px solid #ddd;border-radius:6px;box-sizing: border-box;"
      />

      <div style="margin-top:8px">Select tenure</div>
      <select
        v-model.number="tenure"
        style="width:100%;padding:8px;border-radius:6px;border:1px solid #ddd; background: #fff;"
      >
        <option v-for="m in tenures" :key="m" :value="m">{{ m }} months</option>
      </select>

      <div style="margin-top:12px;background:#f3fdf3;padding:12px;border-radius:6px;font-size: 14px; line-height: 1.6;">
        <div><strong>Returns</strong></div>
        <div>Maturity Value: ₹{{ formatCurrency(maturityValue) }}</div>
        <div>Interest Rate: {{ selected.rate }}% p.a.</div>
        <div>Total Interest: ₹{{ formatCurrency(totalInterest) }}</div>
        <div>Accrued Interest (till today): ₹{{ formatCurrency(accruedInterest) }}</div>
      </div>

      <button
        @click="submit"
        style="margin-top:10px;padding:10px 16px;background:#1976d2;color:#fff;border:none;border-radius:8px;cursor:pointer;font-weight: 600;"
      >
        Submit
      </button>
    </div>
  </div>
</template>

<script>
// Import the mock API
import { bookFd } from '../api/fd'

export default {
  data() {
    return {
      schemes: [
        { name: 'Regular Saver', rate: 6.5, min: 3, max: 6 },
        { name: 'Premium Saver', rate: 7.0, min: 6, max: 9 },
        { name: 'Longterm Growth', rate: 7.5, min: 9, max: 12 },
        { name: 'Tax Saver', rate: 7.2, min: 12, max: 24 }
      ],
      selected: null,
      amount: 10000,
      tenure: null,
      startDate: new Date() // FD starts today
    }
  },
  computed: {
    tenures() {
      if (!this.selected) return []
      let arr = []
      for (let m = this.selected.min; m <= this.selected.max; m++) {
        arr.push(m)
      }
      return arr
    },
    totalInterest() {
      if (!this.selected) return 0
      const r = this.selected.rate / 100
      const t = (this.tenure || 0) / 12 // tenure in years
      return Math.round(this.amount * r * t)
    },
    maturityValue() {
      return this.amount + this.totalInterest
    },
    accruedInterest() {
      if (!this.selected) return 0
      const principal = this.amount
      const rate = this.selected.rate / 100
      const start = this.startDate
      const today = new Date()

      // Set time to 0 to compare dates only
      start.setHours(0, 0, 0, 0)
      today.setHours(0, 0, 0, 0)

      const msDiff = today - start
      const daysDiff = Math.max(0, Math.floor(msDiff / (1000 * 60 * 60 * 24)))

      const interest = principal * rate * (daysDiff / 365)
      return Math.round(interest)
    }
  },
  methods: {
    formatCurrency(value) { return Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 0 }) },
    selectScheme(s) {
      this.selected = s
      this.tenure = s.min
      this.startDate = new Date() // reset start date
    },
    cardStyle(s) {
      return {
        padding: '12px',
        borderRadius: '8px',
        border: this.selected === s ? '2px solid #1976d2' : '1px solid #eee',
        cursor: 'pointer',
        background: '#fff'
      }
    },
    submit() {
      if (this.amount < 1000) {
        alert('Minimum 1000 required')
        return
      }

      // Calculate maturity date
      const maturityDt = new Date(this.startDate)
      maturityDt.setMonth(maturityDt.getMonth() + this.tenure)

      // This payload is perfect. It includes the scheme name.
      const payload = {
        userId: 1,
        amount: this.amount,
        scheme: this.selected.name, // <-- This ensures the scheme name is stored
        interestRate: this.selected.rate,
        tenureMonths: this.tenure,
        startDate: this.startDate.toISOString(),
        maturityDate: maturityDt.toISOString()
      }

      // Call the mock API
      bookFd(payload)
        .then(() => {
          alert('FD booked successfully!')
          // Navigate to the list page.
          // This will cause MyFdAccounts to be mounted and call its `load` method.
          this.$router.push('/fd-list')
        })
        .catch((e) => {
          alert('Error booking FD')
          console.error(e)
        })
    }
  }
}
</script>