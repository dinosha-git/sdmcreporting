package com.leco.sdmc.service;

import java.util.List;

import com.leco.sdmc.QueueModel.MeterDataQueueModel;
import com.leco.sdmc.QueueModel.MeterStatusQueueModel;
import com.leco.sdmc.model.AmiDataModel;
import com.leco.sdmc.model.LPDataModel;
import com.leco.sdmc.model.MeterReqIdUpdateModel;
import com.leco.sdmc.model.NmdLPDataModel;

public interface DbExecutionService {

	//Submit day billing records
	void submitDayBillingDataToDbQueue(MeterDataQueueModel dayBillingModel);
	
	//Submit Load profile dump data
	void submitLpDumpDataToDbQueue(MeterDataQueueModel lpDumpModel);
	
	//Submit Load profile dump data
	void submitNmdLpDumpDataToDbQueue(MeterDataQueueModel nmdLpDumpModel);
	
	//Submit load profile data (API fetched)
	void submitLPDataToDbQueue(MeterDataQueueModel profileDataModel);
	
	//Submit nmd load profile data (API fetched)
	void submitNmdLPDataToDbQueue(MeterDataQueueModel nmdProfileDataModel);
	
	//Submit meter reading data (API fetched)
	void submitReadingDataToDbQueue(MeterDataQueueModel meterReadingModel);
	
	//Submit meter reading data (API fetched)
	void submitBillingReadingToDbQueue(MeterDataQueueModel billingReadingModel);
	
	//Submit status retrieval data
	void submitMeterStatusToDbQueue(MeterDataQueueModel statusRetrievalModel);
	
	//Submit meter inventory data
	void submitMeterInventoryDataToDbQueue(List<AmiDataModel> meterInventoryModel);
	
	//Submit assigned meter inventory data
	void submitAssignedMeterInventoryDataToDbQueue(MeterDataQueueModel assignedMeterInventoryModel);
	
	//Submit communication module inventory data
	void submitComInvenoryDataToDbQueue(List<AmiDataModel> comInventoryModel);
	
	//Submit meter allocation request data
	void submitMeterRequestsToDbQueue(List<AmiDataModel> meterAllocationDataModel);
	
	//Submit communication module allocation request data
	void submitComRequestsToDbQueue(List<AmiDataModel> meterAllocationDataModel);
	
	//Submit assigned meter previous state update
	void submitAssignedMeterStatusUpdateToDbQueue(MeterStatusQueueModel assignedMeterStatusDataModel);
	
	//Submit assigned meter previous state update
	void submitMeterReqIdUpdateToDbQueue(List<MeterReqIdUpdateModel> meterReqIdDataModel);
		
	
	
	//Submit same LP data to db queue
	void submitSameLPDataToDbQueue(List<LPDataModel> samLPDataModel);
	
	//Submit same NMD LP data to db queue
	void submitSameNmdLPDataToDbQueue(List<NmdLPDataModel> samLPDataModel);
	
	
	
	
	
	
	
	
	
	
}
