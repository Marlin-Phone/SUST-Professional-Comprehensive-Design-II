package com.zzyl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.zzyl.base.PageResponse;
import com.zzyl.dto.CheckInApplyDto;
import com.zzyl.dto.CheckInConfigDto;
import com.zzyl.entity.*;
import com.zzyl.enums.BasicEnum;
import com.zzyl.exception.BaseException;
import com.zzyl.mapper.*;
import com.zzyl.service.CheckInService;
import com.zzyl.utils.CodeUtil;
import com.zzyl.utils.UserThreadLocal;
import com.zzyl.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckInServiceImpl implements CheckInService {

    @Autowired
    private CheckInMapper checkInMapper;

    @Override
    public void addCheckIn(CheckIn checkIn) {
        checkInMapper.insert(checkIn);
    }

    @Override
    public CheckIn getCheckInById(Long id) {
        return checkInMapper.selectById(id);
    }

    @Override
    public void updateCheckIn(CheckIn checkIn) {
        checkInMapper.update(checkIn);
    }

    @Override
    public void deleteCheckIn(Long id) {
        checkInMapper.deleteById(id);
    }

    @Override
    public List<CheckIn> getCheckIns(int pageNum, int pageSize, String elderName, String idCardNo) {
        PageHelper.startPage(pageNum, pageSize);
        return checkInMapper.selectByConditions(pageNum, pageSize, elderName, idCardNo);
    }

    /**
     * 分页条件查询
     * @param pageNum
     * @param pageSize
     * @param elderName
     * @param idCardNo
     * @return
     */
    @Override
    public PageResponse<CheckInPageQueryVo> pageQuery(Integer pageNum, Integer pageSize, String elderName, String idCardNo) {
        PageHelper.startPage(pageNum, pageSize);
        List<CheckInPageQueryVo> list =  checkInMapper.selectByPage(elderName, idCardNo);
        Page<CheckInPageQueryVo> page = (Page<CheckInPageQueryVo>) list;
        return PageResponse.of(page, CheckInPageQueryVo.class);
    }

    @Autowired
    private ElderMapper elderMapper;

    @Autowired
    private BedMapper bedMapper;

    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    /**
     * 申请入住
     * @param dto
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void apply(CheckInApplyDto dto) {

        //1.检查老人是否已经入住
        Elder elderDb = elderMapper.selectByIdCardAndStatus(dto.getCheckInElderDto().getIdCardNo(),1);
        if(elderDb != null){
            throw new BaseException(BasicEnum.ELDER_ALREADY_CHECKIN);
        }

        //2.更新床位状态
        bedMapper.updateBedStatusById(dto.getCheckInConfigDto().getBedId(),1);

        //3.新增或更新老人信息
        Bed bed = bedMapper.getBedById(dto.getCheckInConfigDto().getBedId());
        Elder elder = insertOrUpdateElder(dto, bed);

        //生成入住编码
        String checkInCode = CodeUtil.generateCode("RZ", redisTemplate, 5);
        //生成合同编码
        String contractNo = CodeUtil.generateCode("HT", redisTemplate, 5);

        //4.新增合同
        insertContract(dto,elder,checkInCode,contractNo);

        //5.新增入住信息
        insertCheckIn(dto,elder,checkInCode,contractNo);

        //6.新增入住配置
        inserCheckInConfig(dto,bed.getBedNumber(),elder.getId(),checkInCode);

    }

    @Autowired
    private CheckInConfigMapper checkInConfigMapper;

    /**
     * 保存入住配置
     * @param dto
     * @param bedNumber
     * @param elderId
     * @param checkInCode
     */
    private void inserCheckInConfig(CheckInApplyDto dto, String bedNumber, Long elderId, String checkInCode) {
        CheckInConfig checkInConfig = BeanUtil.toBean(dto.getCheckInConfigDto(), CheckInConfig.class);
        checkInConfig.setElderId(elderId);
        checkInConfig.setCheckInCode(checkInCode);
        checkInConfig.setBedNumber(bedNumber);
        //保存在remark中的一个规范----> 楼层id:房间ID:床位ID:楼层名称:房间编号
        CheckInConfigDto checkInConfigDto = dto.getCheckInConfigDto();
        String remark = checkInConfigDto.getFloorId()+":"+checkInConfigDto.getRoomId()+":"+checkInConfigDto.getBedId()+":"+checkInConfigDto.getFloorName()+":"+checkInConfigDto.getCode();
        checkInConfig.setRemark(remark);
        checkInConfigMapper.insert(checkInConfig);

    }

    /**
     * 新增入住信息
     * @param dto
     * @param elder
     * @param checkInCode
     * @param contractNo
     */
    private void insertCheckIn(CheckInApplyDto dto, Elder elder, String checkInCode, String contractNo) {

        //获取当前登录人信息
        String subject = UserThreadLocal.getSubject();
        User user = JSONUtil.toBean(subject, User.class);

        //没办法进行拷贝
        CheckIn checkIn = new CheckIn();
        checkIn.setCheckInCode(checkInCode);
        checkIn.setElderId(elder.getId());
        checkIn.setTitle(elder.getName()+"的入住申请");
        checkIn.setCheckInTime(LocalDateTime.now());
        checkIn.setRemark(contractNo);
        checkIn.setStatus(0);
        checkIn.setOtherApplyInfo(JSONUtil.toJsonStr(dto.getElderFamilyDtoList()));
        checkIn.setApplicat(user.getRealName());
        checkIn.setApplicatId(user.getId());
        checkIn.setDeptNo(user.getDeptNo());
        checkInMapper.insert(checkIn);

    }

    @Autowired
    private ContractMapper contractMapper;

    /**
     * 新增入住合同
     * @param dto
     * @param elder
     * @param checkInCode
     * @param contractNo
     */
    private void insertContract(CheckInApplyDto dto, Elder elder, String checkInCode, String contractNo) {

        Contract contract = BeanUtil.toBean(dto.getCheckInContractDto(), Contract.class);
        contract.setContractNo(contractNo);
        contract.setCheckInNo(checkInCode);
        contract.setElderId(elder.getId());
        contract.setElderName(elder.getName());
        contract.setStartTime(dto.getCheckInConfigDto().getCheckInStartTime());
        contract.setEndTime(dto.getCheckInConfigDto().getCheckInEndTime());
        contract.setStatus(1);
        contractMapper.insert(contract);
    }

    /**
     * 新增或修改老人
     * @param dto
     * @param bed
     */
    private Elder insertOrUpdateElder(CheckInApplyDto dto, Bed bed) {

        Elder elder = BeanUtil.toBean(dto.getCheckInElderDto(), Elder.class);
        elder.setImage(dto.getCheckInElderDto().getOneInchPhoto());
        elder.setStatus(1);
        elder.setBedId(bed.getId());
        elder.setBedNumber(bed.getBedNumber());
        elder.setPhone(dto.getCheckInElderDto().getPhone());

        //根据身份证号查询退住状态的老人
        Elder elderDb = elderMapper.selectByIdCardAndStatus(elder.getIdCardNo(), 0);
        if(elderDb != null){
            elder.setId(elderDb.getId());
            elderMapper.updateByPrimaryKeySelective(elder);
        }else{
            elderMapper.insert(elder);
        }

        return elder;

    }

    /**
     * 入住详情
     * @param id 入住id
     * @return 入住详情
     */
    @Override
    public CheckInDetailVo detail(Long id) {

        CheckInDetailVo vo = new CheckInDetailVo();

        //查询入住信息
        CheckIn checkIn = checkInMapper.selectById(id);

        //查询老人
        Elder elder = elderMapper.selectByPrimaryKey(checkIn.getElderId());
        CheckInElderVo checkInElderVo = BeanUtil.toBean(elder, CheckInElderVo.class);
        checkInElderVo.setOneInchPhoto(elder.getImage());
        vo.setCheckInElderVo(checkInElderVo);

        //查询入住配置
        CheckInConfigVo checkInConfigVo = checkInConfigMapper.selectByElderId(checkIn.getElderId());
        vo.setCheckInConfigVo(checkInConfigVo);

        //合同信息
        CheckInContractVo checkInContractVo = contractMapper.selectByElder(checkIn.getElderId());
        vo.setCheckInContractVo(checkInContractVo);
        //家属信息
        vo.setElderFamilyVoList(JSONUtil.toList(checkIn.getOtherApplyInfo(), ElderFamilyVo.class));
        return vo;
    }
}